package com.example.demo.controller;

import com.example.demo.model.Shop;
import com.example.demo.service.ShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shops")
@RequiredArgsConstructor
public class ShopApiController {

    private final ShopService service;

    @Operation(summary = "Получить список всех магазинов")
    @GetMapping
    public List<Shop> getAll() {
        return service.getAll();
    }

    @Operation(summary = "Получить магазин по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Магазин найден"),
            @ApiResponse(responseCode = "404", description = "Магазин не найден")
    })
    @GetMapping("/{id}")
    public Shop getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @Operation(summary = "Создать новый магазин")
    @PostMapping
    public Shop create(@RequestBody Shop shop) {
        return service.save(shop);
    }

    @Operation(summary = "Обновить данные магазина")
    @PutMapping("/{id}")
    public Shop update(@PathVariable Long id, @RequestBody Shop shop) {
        service.update(id, shop);
        return service.getById(id);
    }

    @Operation(summary = "Удалить магазин")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
