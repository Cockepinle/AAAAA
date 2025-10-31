package com.example.demo.service;

import com.example.demo.model.Customer;
import com.example.demo.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repo;

    public List<Customer> getAll() {
        return repo.findAll();
    }

    public Customer getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Клиент не найден: " + id));
    }

    public Customer save(Customer c) {
        return repo.save(c);
    }

    public boolean delete(Long id) {
        if (repo.existsByIdAndOrdersIsNotEmpty(id)) return false;
        repo.deleteById(id);
        return true;
    }

    public List<Customer> filter(String q) {
        return repo.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(q, q);
    }

    public Customer update(Long id, Customer updated) {
        Customer existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Клиент не найден: " + id));
        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setPhone(updated.getPhone());
        return repo.save(existing);
    }

    // ✅ Новый метод для поиска по email (используется в OrderController)
    public Customer findByEmail(String email) {
        return repo.findByEmailIgnoreCase(email).orElse(null);
    }
}
