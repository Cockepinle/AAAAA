package com.example.demo.controller;

import com.example.demo.model.OrderDetail;
import com.example.demo.service.OrderDetailService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order-details")
@RequiredArgsConstructor
public class OrderDetailApiController {

    private final OrderDetailService service;

    @Operation(summary = "Получить все детали заказов")
    @GetMapping
    public List<OrderDetail> getAll() {
        return service.getAll();
    }

    @Operation(summary = "Получить деталь заказа по ID")
    @GetMapping("/{id}")
    public OrderDetail getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @Operation(summary = "Создать деталь заказа")
    @PostMapping
    public OrderDetail create(@RequestBody OrderDetail detail) {
        return service.save(detail);
    }

    @Operation(summary = "Обновить деталь заказа")
    @PutMapping("/{id}")
    public OrderDetail update(@PathVariable Long id, @RequestBody OrderDetail detail) {
        service.update(id, detail);
        return service.getById(id);
    }

    @Operation(summary = "Удалить деталь заказа")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
