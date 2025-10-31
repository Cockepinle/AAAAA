package com.example.demo.controller;

import com.example.demo.model.OrderDetail;
import com.example.demo.service.OrderDetailService;
import com.example.demo.service.OrderService;
import com.example.demo.service.ProductService;
import com.example.demo.service.SizeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/order-details")
@RequiredArgsConstructor
public class OrderDetailController {

    private final OrderDetailService service;
    private final OrderService orders;
    private final ProductService products;
    private final SizeService sizes;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("details", service.getAll());
        model.addAttribute("orders", orders.getAll());
        model.addAttribute("products", products.getAll());
        model.addAttribute("sizes", sizes.getAll());
        model.addAttribute("detail", new OrderDetail());
        return "order-details";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("detail") OrderDetail detail,
                       BindingResult result,
                       Model model) {
        if (result.hasErrors()) {
            model.addAttribute("details", service.getAll());
            return "order-details";
        }
        service.save(detail);
        return "redirect:/order-details";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("detail", service.getById(id));
        model.addAttribute("orders", orders.getAll());
        model.addAttribute("products", products.getAll());
        model.addAttribute("sizes", sizes.getAll());
        return "order-detail-edit";
    }

    @GetMapping("/view")
    @PreAuthorize("hasAnyRole('USER','MANAGER','ADMIN')")
    public String viewUserDetails(@AuthenticationPrincipal org.springframework.security.core.userdetails.User user, Model m) {
        m.addAttribute("details", service.getByCustomerEmail(user.getUsername()));
        return "order-details";
    }


    @PostMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String update(@PathVariable Long id, @ModelAttribute OrderDetail detail) {
        service.update(id, detail);
        return "redirect:/order-details";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, Model model) {
        if (!service.delete(id)) {
            model.addAttribute("errorMessage", "Нельзя удалить деталь: она связана с заказом.");
            return list(model);
        }
        return "redirect:/order-details";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleIntegrityError(Model model) {
        model.addAttribute("message", "Ошибка: нельзя удалить деталь заказа, связанную с другими таблицами.");
        return "error";
    }
}
