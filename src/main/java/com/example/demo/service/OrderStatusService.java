package com.example.demo.service;

import com.example.demo.model.OrderStatus;
import com.example.demo.repository.OrderStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderStatusService {

    private final OrderStatusRepository repo;

    // 🔹 Получить все статусы
    public List<OrderStatus> getAll() {
        return repo.findAll();
    }

    // 🔹 Получить статус по ID
    public OrderStatus getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Статус не найден: " + id));
    }
    // 🔹 Фильтрация по имени (для поиска в админке)
    public List<OrderStatus> filterByName(String namePart) {
        return repo.findAll()
                .stream()
                .filter(s -> s.getName() != null &&
                        s.getName().toLowerCase().contains(namePart.toLowerCase()))
                .toList();
    }

    // 🔹 Создать или обновить статус
    public OrderStatus save(OrderStatus status) {
        return repo.save(status);
    }

    // 🔹 Обновление по ID
    public OrderStatus update(Long id, OrderStatus updated) {
        OrderStatus existing = getById(id);
        existing.setName(updated.getName());
        return repo.save(existing);
    }

    // 🔹 Удалить статус
    public boolean delete(Long id) {
        if (!repo.existsById(id)) return false;
        repo.deleteById(id);
        return true;
    }
}
