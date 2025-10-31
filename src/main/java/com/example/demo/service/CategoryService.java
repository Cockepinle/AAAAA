package com.example.demo.service;

import com.example.demo.model.Category;
import com.example.demo.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository repo;

    public List<Category> getAll() {
        return repo.findAll();
    }

    public Category getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Категория не найдена: " + id));
    }

    public Category save(Category c) {
        return repo.save(c);
    }

    public boolean delete(Long id) {
        if (repo.existsByIdAndProductsIsNotEmpty(id)) return false;
        repo.deleteById(id);
        return true;
    }

    public Category update(Long id, Category c) {
        Category existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Категория не найдена: " + id));
        existing.setName(c.getName());
        return repo.save(existing);
    }


    public List<Category> filterName(String q) {
        return repo.findByNameContainingIgnoreCase(q);
    }
}
