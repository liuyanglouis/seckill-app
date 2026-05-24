package com.example.seckill.service;

import com.example.seckill.dto.SeckillRequest;
import com.example.seckill.dto.SeckillResponse;

public interface SeckillService {
    SeckillResponse seckill(SeckillRequest request);
    void preloadStock(Long productId, Integer stock);
    Integer getStock(Long productId);
}