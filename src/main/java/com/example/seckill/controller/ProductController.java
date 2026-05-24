package com.example.seckill.controller;

import com.example.seckill.model.Product;
import com.example.seckill.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        Product createdProduct = productService.createProduct(product);
        return ResponseEntity.ok(createdProduct);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @RequestBody Product product) {
        Product updatedProduct = productService.updateProduct(id, product);
        return ResponseEntity.ok(updatedProduct);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/seckill")
    public ResponseEntity<List<Product>> getSeckillProducts() {
        List<Product> products = productService.getSeckillProducts();
        return ResponseEntity.ok(products);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/seckill/start")
    public ResponseEntity<String> startSeckill(
            @PathVariable Long id,
            @RequestParam Integer stock,
            @RequestParam Double price) {
        productService.startSeckill(id, stock, price);
        return ResponseEntity.ok("Seckill started successfully");
    }

    @PostMapping("/{id}/seckill/end")
    public ResponseEntity<String> endSeckill(@PathVariable Long id) {
        productService.endSeckill(id);
        return ResponseEntity.ok("Seckill ended successfully");
    }
}