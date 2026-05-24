package com.example.seckill.service;

import com.example.seckill.model.Order;
import java.util.List;

public interface OrderService {
    Order createOrder(String orderId, Long productId, Long userId, Integer quantity);
    Order getOrderById(Long id);
    Order getOrderByOrderId(String orderId);
    List<Order> getOrdersByUserId(Long userId);
    Order updateOrderStatus(String orderId, Order.OrderStatus status);
    void cancelOrder(String orderId);
}