package com.example.demo.controller;

import com.example.demo.model.Customer;
import com.example.demo.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerApiController {

    private final CustomerService service;

    @Operation(summary = "Получить всех клиентов")
    @GetMapping
    public List<Customer> getAll() {
        return service.getAll();
    }

    @Operation(summary = "Создать клиента")
    @PostMapping
    public Customer create(@RequestBody Customer customer) {
        return service.save(customer);
    }
    @Operation(summary = "Получить клиента по ID")
    @GetMapping("/{id}")
    public Customer getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @Operation(summary = "Обновить клиента")
    @PutMapping("/{id}")
    public Customer update(@PathVariable Long id, @RequestBody Customer details) {
        return service.update(id, details);
    }

    @Operation(summary = "Удалить клиента")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
