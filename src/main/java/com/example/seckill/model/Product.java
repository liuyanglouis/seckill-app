package com.example.seckill.model;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Product {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock = 0;
    private Integer seckillStock = 0;
    private BigDecimal seckillPrice;
    private LocalDateTime seckillStartTime;
    private LocalDateTime seckillEndTime;
    private Integer status = 0; // 0: normal, 1: seckill
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}