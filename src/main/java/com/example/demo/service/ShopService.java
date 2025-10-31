package com.example.demo.service;

import com.example.demo.model.Shop;
import com.example.demo.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service @RequiredArgsConstructor
public class ShopService {
    private final ShopRepository repo;

    public List<Shop> getAll() { return repo.findAll(); }
    public Shop getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Магазин не найден: " + id));
    }
    public Shop save(Shop s) { return repo.save(s); }

    public boolean delete(Long id) {
        if (repo.existsByIdAndProductsIsNotEmpty(id)) return false;
        repo.deleteById(id);
        return true;
    }

    public void update(Long id, Shop updated) {
        Shop existing = repo.findById(id).orElseThrow();
        existing.setName(updated.getName());
        existing.setAddress(updated.getAddress());
        repo.save(existing);
    }


    public List<Shop> filterName(String q) { return repo.findByNameContainingIgnoreCase(q); }
}
