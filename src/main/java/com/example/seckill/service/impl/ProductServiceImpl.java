package com.example.seckill.service.impl;

import com.example.seckill.model.Product;
import com.example.seckill.repository.ProductRepository;
import com.example.seckill.service.ProductService;
import com.example.seckill.service.SeckillService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SeckillService seckillService;

    @Override
    public Product createProduct(Product product) {
        if (product.getStock() == null || product.getStock() < 0) {
            product.setStock(0);
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }
        product.setStatus(0); // Normal status
        return productRepository.save(product);
    }

    @Override
    public Product updateProduct(Long id, Product product) {
        Product existingProduct = getProductById(id);

        if (product.getName() != null) {
            existingProduct.setName(product.getName());
        }
        if (product.getDescription() != null) {
            existingProduct.setDescription(product.getDescription());
        }
        if (product.getPrice() != null && product.getPrice().compareTo(BigDecimal.ZERO) > 0) {
            existingProduct.setPrice(product.getPrice());
        }
        if (product.getStock() != null && product.getStock() >= 0) {
            existingProduct.setStock(product.getStock());
        }

        return productRepository.save(existingProduct);
    }

    @Override
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> getSeckillProducts() {
        return productRepository.findByStatus(1); // Status 1 = seckill
    }

    @Override
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
        log.info("Deleted product: {}", id);
    }

    @Override
    public void startSeckill(Long productId, Integer seckillStock, Double seckillPrice) {
        Product product = getProductById(productId);

        if (product.getStock() < seckillStock) {
            throw new IllegalArgumentException("Seckill stock cannot exceed available stock");
        }

        product.setSeckillStock(seckillStock);
        product.setSeckillPrice(BigDecimal.valueOf(seckillPrice));
        product.setSeckillStartTime(LocalDateTime.now());
        product.setSeckillEndTime(LocalDateTime.now().plusHours(2)); // 2-hour seckill duration
        product.setStatus(1); // Seckill status

        productRepository.save(product);

        // Preload stock to Redis
        seckillService.preloadStock(productId, seckillStock);

        log.info("Started seckill for product {} with stock {} and price {}",
                productId, seckillStock, seckillPrice);
    }

    @Override
    public void endSeckill(Long productId) {
        Product product = getProductById(productId);

        // Update remaining stock
        Integer remainingStock = seckillService.getStock(productId);
        if (remainingStock > 0) {
            product.setStock(product.getStock() - (product.getSeckillStock() - remainingStock));
        }

        // Reset seckill fields
        product.setSeckillStock(0);
        product.setSeckillPrice(null);
        product.setSeckillEndTime(LocalDateTime.now());
        product.setStatus(0); // Normal status

        productRepository.save(product);

        log.info("Ended seckill for product {}", productId);
    }
}