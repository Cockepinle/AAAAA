package com.example.demo.controller;

import com.example.demo.model.OrderStatus;
import com.example.demo.service.OrderStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/order-statuses")
@RequiredArgsConstructor
public class OrderStatusController {

    private final OrderStatusService service;

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("statuses",
                q == null || q.isEmpty() ? service.getAll() : service.filterByName(q));
        model.addAttribute("status", new OrderStatus());
        model.addAttribute("q", q);
        return "order-statuses";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("status") OrderStatus status,
                       BindingResult result,
                       Model model) {
        if (result.hasErrors()) {
            model.addAttribute("statuses", service.getAll());
            return "order-statuses";
        }
        service.save(status);
        return "redirect:/order-statuses";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("status", service.getById(id));
        return "order-status-edit";
    }



    @PostMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String update(@PathVariable Long id, @ModelAttribute OrderStatus status) {
        service.update(id, status);
        return "redirect:/order-statuses";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, Model model) {
        if (!service.delete(id)) {
            model.addAttribute("errorMessage", "Нельзя удалить статус: есть заказы с этим статусом.");
            return list(null, model);
        }
        return "redirect:/order-statuses";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleIntegrityError(Model model) {
        model.addAttribute("message", "Нельзя удалить статус, пока он используется заказами.");
        return "error";
    }
}
