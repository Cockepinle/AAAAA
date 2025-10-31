package com.example.demo.controller;

import com.example.demo.model.Category;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final RestTemplate rest = new RestTemplate();
    private static final String API_URL = "http://localhost:8080/api/categories";

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<List<Category>> response = rest.exchange(
                API_URL,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<List<Category>>() {}
        );

        List<Category> categories = response.getBody();

        if (q != null && !q.isEmpty()) {
            categories = categories.stream()
                    .filter(c -> c.getName().toLowerCase().contains(q.toLowerCase()))
                    .toList();
        }

        model.addAttribute("categories", categories);
        model.addAttribute("category", new Category());
        model.addAttribute("q", q);
        return "categories";
    }

    @PostMapping
    public String save(@ModelAttribute("category") Category c) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Category> entity = new HttpEntity<>(c, headers);
        rest.postForEntity(API_URL, entity, Category.class);
        return "redirect:/categories";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Category category) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Category> entity = new HttpEntity<>(category, headers);
        rest.exchange(API_URL + "/" + id, HttpMethod.PUT, entity, Void.class);
        return "redirect:/categories";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        rest.exchange(API_URL + "/" + id, HttpMethod.DELETE, null, Void.class);
        return "redirect:/categories";
    }
}
