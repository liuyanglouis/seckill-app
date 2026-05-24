package com.example.seckill.dto;

import lombok.Data;

@Data
public class SeckillRequest {
    private Long productId;
    private Integer quantity;
    private Long userId;
}