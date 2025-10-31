package com.example.demo.service;

import com.example.demo.model.OrderDetail;
import com.example.demo.model.Order;
import com.example.demo.model.Product;
import com.example.demo.model.Size;
import com.example.demo.repository.OrderDetailRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.SizeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderDetailService {

    private final OrderDetailRepository repo;
    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
    private final SizeRepository sizeRepo;

    public List<OrderDetail> getAll() {
        return repo.findAll();
    }
    public List<OrderDetail> getByCustomerEmail(String email) {
        return repo.findAll().stream()
                .filter(d -> d.getOrder() != null
                        && d.getOrder().getCustomer() != null
                        && email.equalsIgnoreCase(d.getOrder().getCustomer().getEmail()))
                .toList();
    }

    public OrderDetail getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Деталь заказа не найдена: " + id));
    }

    public OrderDetail save(OrderDetail detail) {
        Order order = orderRepo.findById(detail.getOrder().getId())
                .orElseThrow(() -> new RuntimeException("Заказ не найден"));
        Product product = productRepo.findById(detail.getProduct().getId())
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        detail.setOrder(order);
        detail.setProduct(product);

        if (detail.getSize() != null && detail.getSize().getId() != null) {
            Size size = sizeRepo.findById(detail.getSize().getId())
                    .orElseThrow(() -> new RuntimeException("Размер не найден"));
            detail.setSize(size);
        }

        return repo.save(detail);
    }

    public void update(Long id, OrderDetail updated) {
        OrderDetail existing = getById(id);
        existing.setQuantity(updated.getQuantity());
        existing.setPrice(updated.getPrice());
        existing.setProduct(updated.getProduct());
        existing.setSize(updated.getSize());
        existing.setOrder(updated.getOrder());
        repo.save(existing);
    }

    public boolean delete(Long id) {
        if (!repo.existsById(id)) return false;
        repo.deleteById(id);
        return true;
    }
}
