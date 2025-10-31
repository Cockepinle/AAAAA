package com.example.demo.service;

import com.example.demo.model.Product;
import com.example.demo.model.Size;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.SizeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final SizeRepository sizeRepository;

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public Product save(Product product) {
        if (product.getSizes() != null && !product.getSizes().isEmpty()) {
            List<Size> sizes = sizeRepository.findAllById(
                    product.getSizes().stream().map(Size::getId).toList()
            );
            product.setSizes(sizes);
        }
        return productRepository.save(product);
    }

    public boolean delete(Long id) {
        if (!productRepository.existsById(id)) return false;
        productRepository.deleteById(id);
        return true;
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Товар не найден: " + id));
    }

    public void update(Long id, Product updated) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Товар не найден: " + id));
        existing.setName(updated.getName());
        existing.setMaterial(updated.getMaterial());
        existing.setPrice(updated.getPrice());
        existing.setCategory(updated.getCategory());
        existing.setShop(updated.getShop());
        existing.setSizes(updated.getSizes());
        productRepository.save(existing);
    }

    public List<Product> filterMaterial(String m) {
        return productRepository.findByMaterialContainingIgnoreCase(m);
    }

    public List<Product> sortAsc() {
        return productRepository.findAllByOrderByPriceAsc();
    }

    public List<Product> sortDesc() {
        return productRepository.findAllByOrderByPriceDesc();
    }
}
