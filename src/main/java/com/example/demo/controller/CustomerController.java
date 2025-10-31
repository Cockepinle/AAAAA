package com.example.demo.controller;

import com.example.demo.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final RestTemplate restTemplate;

    @Value("${api.base-url:http://localhost:8080/api/customers}")
    private String apiUrl;

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model m) {
        ResponseEntity<Customer[]> response = restTemplate.getForEntity(apiUrl, Customer[].class);
        List<Customer> customers = Arrays.asList(response.getBody());

        if (q != null && !q.isEmpty()) {
            customers = customers.stream()
                    .filter(c -> c.getName().toLowerCase().contains(q.toLowerCase()))
                    .toList();
        }

        m.addAttribute("customers", customers);
        m.addAttribute("customer", new Customer());
        m.addAttribute("q", q);
        return "customers";
    }

    @PostMapping
    public String save(@ModelAttribute Customer c) {
        restTemplate.postForEntity(apiUrl, c, Customer.class);
        return "redirect:/customers";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, Model m) {
        try {
            restTemplate.delete(apiUrl + "/" + id);
        } catch (Exception e) {
            m.addAttribute("errorMessage", "Нельзя удалить клиента: есть связанные заказы.");
            return list(null, m);
        }
        return "redirect:/customers";
    }

    @GetMapping("/edit/{id}")
    public String editCustomerForm(@PathVariable Long id, Model model) {
        Customer c = restTemplate.getForObject(apiUrl + "/" + id, Customer.class);
        model.addAttribute("customer", c);
        return "customer-edit";
    }

    @PostMapping("/edit/{id}")
    public String updateCustomer(@PathVariable Long id, @ModelAttribute Customer c) {
        restTemplate.put(apiUrl + "/" + id, c);
        return "redirect:/customers";
    }

    @PostMapping("/delete-multiple")
    public String deleteMultiple(@RequestParam(name = "ids", required = false) Long[] ids, Model m) {
        if (ids != null) {
            boolean hasError = false;
            for (Long id : ids) {
                try {
                    restTemplate.delete(apiUrl + "/" + id);
                } catch (Exception e) {
                    hasError = true;
                }
            }
            if (hasError) {
                m.addAttribute("errorMessage", "Некоторые клиенты не удалены, так как у них есть заказы.");
            }
        }
        return "redirect:/customers";
    }
}
