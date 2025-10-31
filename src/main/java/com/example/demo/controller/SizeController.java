package com.example.demo.controller;

import com.example.demo.model.Size;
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
@RequestMapping("/sizes")
@RequiredArgsConstructor
public class SizeController {

    private final RestTemplate restTemplate;

    @Value("${api.base-url:http://localhost:8080/api/sizes}")
    private String apiUrl;

    // --------------------- LIST ---------------------
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public String list(Model model) {
        ResponseEntity<Size[]> response = restTemplate.getForEntity(apiUrl, Size[].class);
        List<Size> sizes = Arrays.asList(response.getBody());

        model.addAttribute("sizes", sizes);
        model.addAttribute("size", new Size());
        return "sizes";
    }

    // --------------------- CREATE ---------------------
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public String save(@ModelAttribute Size size, Model model) {
        try {
            restTemplate.postForEntity(apiUrl, size, Size.class);
            return "redirect:/sizes";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Ошибка при сохранении размера: " + e.getMessage());
            return list(model);
        }
    }

    // --------------------- EDIT FORM ---------------------
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String editForm(@PathVariable Long id, Model model) {
        Size size = restTemplate.getForObject(apiUrl + "/" + id, Size.class);
        model.addAttribute("size", size);
        return "size-edit";
    }

    // --------------------- UPDATE ---------------------
    @PostMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String update(@PathVariable Long id, @ModelAttribute Size size, Model model) {
        try {
            restTemplate.put(apiUrl + "/" + id, size);
            return "redirect:/sizes";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Ошибка при обновлении размера: " + e.getMessage());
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
            model.addAttribute("errorMessage", "Нельзя удалить размер: он используется в товарах.");
            return list(model);
        }
        return "redirect:/sizes";
    }

    // --------------------- DELETE MULTIPLE ---------------------
    @PostMapping("/delete-multiple")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteMultiple(@RequestParam(value = "ids", required = false) Long[] ids, Model model) {
        if (ids != null) {
            for (Long id : ids) {
                try {
                    restTemplate.delete(apiUrl + "/" + id);
                } catch (Exception e) {
                    model.addAttribute("errorMessage", "Некоторые размеры не были удалены: " + e.getMessage());
                }
            }
        }
        return "redirect:/sizes";
    }

    // --------------------- ERROR HANDLER ---------------------
    @ExceptionHandler(Exception.class)
    public String handleError(Model model, Exception e) {
        model.addAttribute("message", "Ошибка при выполнении операции: " + e.getMessage());
        return "error";
    }
}
