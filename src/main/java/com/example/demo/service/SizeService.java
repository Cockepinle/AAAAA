package com.example.demo.service;

import com.example.demo.model.Size;
import com.example.demo.repository.SizeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SizeService {

    private final SizeRepository repo;

    public List<Size> getAll() {
        return repo.findAll();
    }

    public Size getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Размер не найден: " + id));
    }

    public Size save(Size size) {
        return repo.save(size);
    }

    public void update(Long id, Size updated) {
        Size existing = getById(id);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        repo.save(existing);
    }

    public boolean delete(Long id) {
        if (!repo.existsById(id)) return false;
        repo.deleteById(id);
        return true;
    }

    public List<Size> filterByName(String name) {
        return repo.findByNameContainingIgnoreCase(name);
    }
}
