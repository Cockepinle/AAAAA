package com.example.demo.controller;

import com.example.demo.model.Customer;
import com.example.demo.model.Order;
import com.example.demo.model.Product;
import com.example.demo.model.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final RestTemplate restTemplate;

    @Value("${api.base-url:http://localhost:8080/api}")
    private String apiBase;

    // --------------------- LIST ---------------------
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','USER')")
    public String list(@RequestParam(required = false) String sort, Model m) {
        String ordersUrl = apiBase + "/orders";
        if ("asc".equals(sort)) ordersUrl += "?sort=asc";
        if ("desc".equals(sort)) ordersUrl += "?sort=desc";

        ResponseEntity<Order[]> response = restTemplate.getForEntity(ordersUrl, Order[].class);
        m.addAttribute("orders", Arrays.asList(response.getBody()));

        m.addAttribute("today", LocalDate.now());
        m.addAttribute("customers", Arrays.asList(restTemplate.getForObject(apiBase + "/customers", Customer[].class)));
        m.addAttribute("products", Arrays.asList(restTemplate.getForObject(apiBase + "/products", Product[].class)));
        m.addAttribute("statuses", Arrays.asList(restTemplate.getForObject(apiBase + "/order-statuses", Object[].class)));
        return "orders";
    }

    // --------------------- DETAILS ---------------------
    @GetMapping("/details/{id}")
    @PreAuthorize("hasAnyRole('USER','MANAGER','ADMIN')")
    public String viewOrderDetails(@PathVariable Long id, Model model) {
        Order order = restTemplate.getForObject(apiBase + "/orders/" + id, Order.class);
        model.addAttribute("order", order);
        return "order-details";
    }

    // --------------------- CREATE ---------------------
    @GetMapping("/create")
    @PreAuthorize("hasRole('USER')")
    public String showCreateForm(Model model) {
        model.addAttribute("products", Arrays.asList(restTemplate.getForObject(apiBase + "/products", Product[].class)));
        model.addAttribute("sizes", Arrays.asList(restTemplate.getForObject(apiBase + "/sizes", Size[].class)));
        model.addAttribute("today", LocalDate.now());
        return "order-create";
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public String create(@RequestParam LocalDate orderDate,
                         @RequestParam(name = "productIds") Long[] productIds,
                         @RequestParam Long sizeId,
                         @AuthenticationPrincipal org.springframework.security.core.userdetails.User user,
                         Model model) {

        if (productIds == null || productIds.length == 0) {
            model.addAttribute("errorMessage", "Ошибка: выберите хотя бы один товар.");
            return "order-create";
        }

        // Проверяем/создаём покупателя через API
        Customer[] all = restTemplate.getForObject(apiBase + "/customers", Customer[].class);
        Customer customer = Arrays.stream(all)
                .filter(c -> c.getEmail().equals(user.getUsername()))
                .findFirst()
                .orElseGet(() -> {
                    Customer newCustomer = new Customer();
                    newCustomer.setName(user.getUsername().split("@")[0]);
                    newCustomer.setEmail(user.getUsername());
                    return restTemplate.postForObject(apiBase + "/customers", newCustomer, Customer.class);
                });

        // Создаём заказ
        Order order = new Order();
        order.setOrderDate(orderDate);
        order.setCustomer(customer);
        order.setProducts(Arrays.stream(productIds)
                .map(id -> restTemplate.getForObject(apiBase + "/products/" + id, Product.class))
                .toList());
        order.setSize(restTemplate.getForObject(apiBase + "/sizes/" + sizeId, Size.class));

        restTemplate.postForEntity(apiBase + "/orders", order, Order.class);
        return "redirect:/orders/view";
    }

    @GetMapping("/view")
    @PreAuthorize("hasAnyRole('USER','MANAGER','ADMIN')")
    public String viewOrders(@RequestParam(required = false) String sort,
                             Model m,
                             @AuthenticationPrincipal org.springframework.security.core.userdetails.User user) {

        boolean isUser = user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER"));

        String url = apiBase + "/orders";
        if (isUser) url += "/by-customer?email=" + user.getUsername();
        else if (sort != null) url += "?sort=" + sort;

        Order[] result = restTemplate.getForObject(url, Order[].class);
        m.addAttribute("orders", Arrays.asList(result));
        return "orders-view";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String editForm(@PathVariable Long id, Model model) {
        Order order = restTemplate.getForObject(apiBase + "/orders/" + id, Order.class);
        model.addAttribute("order", order);
        model.addAttribute("customers", Arrays.asList(restTemplate.getForObject(apiBase + "/customers", Customer[].class)));
        model.addAttribute("products", Arrays.asList(restTemplate.getForObject(apiBase + "/products", Product[].class)));
        model.addAttribute("statuses", Arrays.asList(restTemplate.getForObject(apiBase + "/order-statuses", Object[].class)));
        return "order-edit";
    }

    @PostMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String update(@PathVariable Long id, @ModelAttribute Order order, Model model) {
        try {
            restTemplate.put(apiBase + "/orders/" + id, order);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Ошибка при обновлении заказа: " + e.getMessage());
            return "error";
        }
        return "redirect:/orders";
    }

    @GetMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(@PathVariable Long id, Model model) {
        try {
            restTemplate.delete(apiBase + "/orders/" + id);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Нельзя удалить заказ: есть связанные данные.");
            return list(null, model);
        }
        return "redirect:/orders";
    }

    @ExceptionHandler(Exception.class)
    public String handleError(Model model, Exception e) {
        model.addAttribute("message", "Ошибка при выполнении операции: " + e.getMessage());
        return "error";
    }
}
