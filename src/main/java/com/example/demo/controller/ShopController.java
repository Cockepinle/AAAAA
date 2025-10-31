package com.example.demo.controller;

import com.example.demo.model.Shop;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/shops")
@RequiredArgsConstructor
public class ShopController {

    private final RestTemplate restTemplate;

    @Value("${api.base-url:http://localhost:8080/api/shops}")
    private String apiUrl;

    // --------------------- LIST ---------------------
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','USER')")
    public String list(@RequestParam(required = false) String q, Model model) {
        ResponseEntity<Shop[]> response = restTemplate.getForEntity(apiUrl, Shop[].class);
        List<Shop> shops = Arrays.asList(response.getBody());

        if (q != null && !q.isEmpty()) {
            shops = shops.stream()
                    .filter(s -> s.getName().toLowerCase().contains(q.toLowerCase()))
                    .toList();
        }

        model.addAttribute("shops", shops);
        model.addAttribute("shop", new Shop());
        model.addAttribute("q", q);
        return "shops";
    }

    // --------------------- CREATE ---------------------
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String save(@ModelAttribute Shop shop, Model model) {
        try {
            restTemplate.postForEntity(apiUrl, shop, Shop.class);
            return "redirect:/shops";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Ошибка при создании магазина: " + e.getMessage());
            return list(null, model);
        }
    }

    // --------------------- EDIT FORM ---------------------
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String editForm(@PathVariable Long id, Model model) {
        Shop shop = restTemplate.getForObject(apiUrl + "/" + id, Shop.class);
        model.addAttribute("shop", shop);
        return "shop-edit";
    }

    // --------------------- UPDATE ---------------------
    @PostMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String update(@PathVariable Long id, @ModelAttribute Shop shop, Model model) {
        try {
            restTemplate.put(apiUrl + "/" + id, shop);
            return "redirect:/shops";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Ошибка при обновлении магазина: " + e.getMessage());
            return "error";
        }
    }

    // --------------------- DELETE ---------------------
    @GetMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(@PathVariable Long id, Model model) {
        try {
            restTemplate.delete(apiUrl + "/" + id);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Нельзя удалить магазин: в нём есть связанные товары.");
            return list(null, model);
        }
        return "redirect:/shops";
    }

    // --------------------- DELETE MULTIPLE ---------------------
    @PostMapping("/delete-multiple")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteMultiple(@RequestParam(value = "ids", required = false) Long[] ids, Model model) {
        if (ids != null) {
            boolean hasError = false;
            for (Long id : ids) {
                try {
                    restTemplate.delete(apiUrl + "/" + id);
                } catch (Exception e) {
                    hasError = true;
                }
            }
            if (hasError)
                model.addAttribute("errorMessage", "Некоторые магазины не удалены, так как содержат связанные товары.");
        }
        return "redirect:/shops";
    }

    // --------------------- ERROR HANDLER ---------------------
    @ExceptionHandler(Exception.class)
    public String handleError(Model model, Exception e) {
        model.addAttribute("message", "Ошибка при выполнении операции: " + e.getMessage());
        return "error";
    }
}
