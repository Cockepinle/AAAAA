package com.example.demo.controller;

import com.example.demo.model.OrderStatus;
import com.example.demo.service.OrderStatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order-statuses")
@RequiredArgsConstructor
public class OrderStatusApiController {

    private final OrderStatusService service;

    @Operation(summary = "Получить список всех статусов заказов")
    @GetMapping
    public List<OrderStatus> getAll() {
        return service.getAll();
    }

    @Operation(summary = "Получить статус по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Статус найден"),
            @ApiResponse(responseCode = "404", description = "Статус не найден")
    })
    @GetMapping("/{id}")
    public OrderStatus getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @Operation(summary = "Создать новый статус")
    @PostMapping
    public OrderStatus create(@RequestBody OrderStatus status) {
        return service.save(status);
    }

    @Operation(summary = "Обновить статус")
    @PutMapping("/{id}")
    public OrderStatus update(@PathVariable Long id, @RequestBody OrderStatus status) {
        service.update(id, status);
        return service.getById(id);
    }

    @Operation(summary = "Удалить статус заказа")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
