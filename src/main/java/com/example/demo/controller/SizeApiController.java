package com.example.demo.controller;

import com.example.demo.model.Size;
import com.example.demo.service.SizeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/sizes")
@RequiredArgsConstructor
public class SizeApiController {

    private final SizeService service;

    @Operation(summary = "Получить список всех размеров")
    @GetMapping
    public List<Size> getAll() {
        return service.getAll();
    }

    @Operation(summary = "Получить размер по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Размер найден"),
            @ApiResponse(responseCode = "404", description = "Размер не найден")
    })
    @GetMapping("/{id}")
    public Size getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @Operation(summary = "Создать новый размер")
    @PostMapping
    public Size create(@RequestBody Size size) {
        return service.save(size);
    }

    @Operation(summary = "Обновить размер")
    @PutMapping("/{id}")
    public Size update(@PathVariable Long id, @RequestBody Size size) {
        service.update(id, size);
        return service.getById(id);
    }

    @Operation(summary = "Удалить размер")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
