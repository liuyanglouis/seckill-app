package com.example.seckill.model;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Order {
    private Long id;
    private String orderId;
    private Long productId;
    private Long userId;
    private Integer quantity;
    private BigDecimal totalPrice;
    private OrderStatus status = OrderStatus.PENDING;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public enum OrderStatus {
        PENDING,
        PAID,
        SHIPPED,
        COMPLETED,
        CANCELLED
    }
}