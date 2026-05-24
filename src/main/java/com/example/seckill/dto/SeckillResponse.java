package com.example.seckill.dto;

import lombok.Data;

@Data
public class SeckillResponse {
    private boolean success;
    private String message;
    private String orderId;
    private Long productId;
    private Integer quantity;

    public static SeckillResponse success(String orderId, Long productId, Integer quantity) {
        SeckillResponse response = new SeckillResponse();
        response.setSuccess(true);
        response.setMessage("Seckill successful");
        response.setOrderId(orderId);
        response.setProductId(productId);
        response.setQuantity(quantity);
        return response;
    }

    public static SeckillResponse failure(String message) {
        SeckillResponse response = new SeckillResponse();
        response.setSuccess(false);
        response.setMessage(message);
        return response;
    }
}