package com.example.seckill.repository;

import com.example.seckill.model.Product;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ProductRepository {
    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(idGenerator.getAndIncrement());
            product.setCreatedAt(java.time.LocalDateTime.now());
            product.setUpdatedAt(java.time.LocalDateTime.now());
        } else {
            product.setUpdatedAt(java.time.LocalDateTime.now());
        }
        products.put(product.getId(), product);
        return product;
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    public List<Product> findByStatus(Integer status) {
        return products.values().stream()
                .filter(product -> product.getStatus().equals(status))
                .toList();
    }

    public void delete(Product product) {
        products.remove(product.getId());
    }

    public void deleteById(Long id) {
        products.remove(id);
    }
}