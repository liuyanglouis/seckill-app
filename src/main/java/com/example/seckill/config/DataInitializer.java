package com.example.seckill.config;

import com.example.seckill.model.Product;
import com.example.seckill.repository.ProductRepository;
import com.example.seckill.service.SeckillService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Configuration
public class DataInitializer {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SeckillService seckillService;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            log.info("Initializing sample data...");

            // Create sample products
            Product product1 = new Product();
            product1.setName("iPhone 15 Pro");
            product1.setDescription("Latest iPhone with advanced camera system");
            product1.setPrice(new BigDecimal("999.99"));
            product1.setStock(100);
            productRepository.save(product1);

            Product product2 = new Product();
            product2.setName("Samsung Galaxy S24");
            product2.setDescription("Flagship Android smartphone");
            product2.setPrice(new BigDecimal("899.99"));
            product2.setStock(150);
            productRepository.save(product2);

            Product product3 = new Product();
            product3.setName("PlayStation 5");
            product3.setDescription("Next-gen gaming console");
            product3.setPrice(new BigDecimal("499.99"));
            product3.setStock(50);
            productRepository.save(product3);

            Product product4 = new Product();
            product4.setName("MacBook Pro 16\"");
            product4.setDescription("Professional laptop for creators");
            product4.setPrice(new BigDecimal("2499.99"));
            product4.setStock(30);
            productRepository.save(product4);

            // Start a seckill for product 1
            product1.setSeckillStock(20);
            product1.setSeckillPrice(new BigDecimal("799.99"));
            product1.setSeckillStartTime(LocalDateTime.now());
            product1.setSeckillEndTime(LocalDateTime.now().plusHours(2));
            product1.setStatus(1);
            productRepository.save(product1);

            // Preload seckill stock to Redis
            seckillService.preloadStock(product1.getId(), product1.getSeckillStock());

            log.info("Sample data initialized successfully");
            log.info("Product 1 (iPhone 15 Pro) has seckill enabled with 20 units at $799.99");
            log.info("Seckill will end at: {}", product1.getSeckillEndTime());
        };
    }
}