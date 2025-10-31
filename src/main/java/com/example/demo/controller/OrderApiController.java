package com.example.demo.controller;

import com.example.demo.model.Order;
import com.example.demo.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderApiController {

    private final OrderService service;

    @Operation(summary = "Получить все заказы")
    @GetMapping
    public List<Order> getAll() {
        return service.getAll();
    }

    @Operation(summary = "Создать заказ")
    @PostMapping
    public Order create(@RequestBody Order order) {
        return service.save(order);
    }

    @Operation(summary = "Обновить заказ")
    @PutMapping("/{id}")
    public Order update(@PathVariable Long id, @RequestBody Order updated) {
        return service.update(id, updated);
    }
    @Operation(summary = "Получить заказ по ID")
    @GetMapping("/{id}")
    public Order getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @Operation(summary = "Удалить заказ")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
