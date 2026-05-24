package com.example.seckill.service;

import com.example.seckill.model.Product;
import java.util.List;

public interface ProductService {
    Product createProduct(Product product);
    Product updateProduct(Long id, Product product);
    Product getProductById(Long id);
    List<Product> getAllProducts();
    List<Product> getSeckillProducts();
    void deleteProduct(Long id);
    void startSeckill(Long productId, Integer seckillStock, Double seckillPrice);
    void endSeckill(Long productId);
}