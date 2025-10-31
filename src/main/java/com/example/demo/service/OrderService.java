package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepo;
    private final CustomerRepository customerRepo;
    private final ProductRepository productRepo;
    private final OrderStatusRepository statusRepo;
    private final SizeRepository sizeRepo; // ✅ добавлено

    // 🔹 Получить все заказы
    public List<Order> getAll() {
        return orderRepo.findAll();
    }

    // 🔹 Получить заказ по ID
    public Order getById(Long id) {
        return orderRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Заказ не найден: " + id));
    }

    // 🔹 Сохранить новый заказ
    public Order save(Order order) {
        if (order.getCustomer() != null && order.getCustomer().getId() != null) {
            var customer = customerRepo.findById(order.getCustomer().getId())
                    .orElseThrow(() -> new RuntimeException("Клиент не найден"));
            order.setCustomer(customer);
        }

        if (order.getProducts() != null && !order.getProducts().isEmpty()) {
            var products = productRepo.findAllById(
                    order.getProducts().stream().map(Product::getId).toList()
            );
            order.setProducts(products);
        }

        if (order.getStatus() != null && order.getStatus().getId() != null) {
            var status = statusRepo.findById(order.getStatus().getId())
                    .orElseThrow(() -> new RuntimeException("Статус не найден"));
            order.setStatus(status);
        }

        return orderRepo.save(order);
    }

    // 🔹 Обновление для REST API (использует Order из тела JSON)
    public Order update(Long id, Order updated) {
        Order existing = getById(id);

        if (updated.getCustomer() != null && updated.getCustomer().getId() != null) {
            var customer = customerRepo.findById(updated.getCustomer().getId())
                    .orElseThrow(() -> new RuntimeException("Клиент не найден"));
            existing.setCustomer(customer);
        }

        if (updated.getProducts() != null && !updated.getProducts().isEmpty()) {
            var products = productRepo.findAllById(
                    updated.getProducts().stream().map(Product::getId).toList()
            );
            existing.setProducts(products);
        }

        if (updated.getStatus() != null && updated.getStatus().getId() != null) {
            var status = statusRepo.findById(updated.getStatus().getId())
                    .orElseThrow(() -> new RuntimeException("Статус не найден"));
            existing.setStatus(status);
        }

        existing.setOrderDate(updated.getOrderDate());
        return orderRepo.save(existing);
    }

    // 🔹 Обновление для MVC формы (используется в OrderController)
    public Order update(Long id,
                        LocalDate orderDate,
                        Long customerId,
                        List<Long> productIds,
                        Long statusId) {

        Order existing = getById(id);

        var customer = customerRepo.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Клиент не найден"));

        var products = productRepo.findAllById(productIds);
        if (products.isEmpty())
            throw new RuntimeException("Товары не найдены");

        var status = statusRepo.findById(statusId)
                .orElseThrow(() -> new RuntimeException("Статус не найден"));

        existing.setOrderDate(orderDate);
        existing.setCustomer(customer);
        existing.setProducts(products);
        existing.setStatus(status);

        return orderRepo.save(existing);
    }

    // 🔹 Сортировка
    public List<Order> sortAsc() {
        return orderRepo.findAll()
                .stream()
                .sorted((a, b) -> a.getOrderDate().compareTo(b.getOrderDate()))
                .toList();
    }

    public List<Order> sortDesc() {
        return orderRepo.findAll()
                .stream()
                .sorted((a, b) -> b.getOrderDate().compareTo(a.getOrderDate()))
                .toList();
    }

    // 🔹 Поиск по email клиента
    public List<Order> getByCustomerEmail(String email) {
        return orderRepo.findByCustomerEmailIgnoreCase(email);
    }
    public Order create(LocalDate orderDate, Long customerId, List<Long> productIds, Long sizeId) {
        Customer customer = customerRepo.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Клиент не найден"));

        List<Product> products = productRepo.findAllById(productIds);
        if (products.isEmpty()) throw new RuntimeException("Товары не найдены");

        Size size = sizeRepo.findById(sizeId)
                .orElseThrow(() -> new RuntimeException("Размер не найден"));

        Order order = new Order();
        order.setOrderDate(orderDate);
        order.setCustomer(customer);
        order.setProducts(products);
        order.setSize(size);
        return orderRepo.save(order);
    }


    // 🔹 Удаление
    public boolean delete(Long id) {
        if (!orderRepo.existsById(id)) return false;
        orderRepo.deleteById(id);
        return true;
    }
}
