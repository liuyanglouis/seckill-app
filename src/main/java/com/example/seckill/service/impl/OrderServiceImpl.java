package com.example.seckill.service.impl;

import com.example.seckill.model.Order;
import com.example.seckill.model.Product;
import com.example.seckill.repository.OrderRepository;
import com.example.seckill.repository.ProductRepository;
import com.example.seckill.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public Order createOrder(String orderId, Long productId, Long userId, Integer quantity) {
        // Get product to calculate price
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));

        // Calculate total price (use seckill price if available, otherwise regular price)
        BigDecimal unitPrice = product.getSeckillPrice() != null ?
                product.getSeckillPrice() : product.getPrice();
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));

        // Create order
        Order order = new Order();
        order.setOrderId(orderId);
        order.setProductId(productId);
        order.setUserId(userId);
        order.setQuantity(quantity);
        order.setTotalPrice(totalPrice);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);
        log.info("Created order: orderId={}, productId={}, userId={}, quantity={}, totalPrice={}",
                orderId, productId, userId, quantity, totalPrice);

        return savedOrder;
    }

    @Override
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
    }

    @Override
    public Order getOrderByOrderId(String orderId) {
        return orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with orderId: " + orderId));
    }

    @Override
    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findAll().stream()
                .filter(order -> order.getUserId().equals(userId))
                .toList();
    }

    @Override
    public Order updateOrderStatus(String orderId, Order.OrderStatus status) {
        Order order = getOrderByOrderId(orderId);
        order.setStatus(status);
        order.setUpdateTime(LocalDateTime.now());

        Order updatedOrder = orderRepository.save(order);
        log.info("Updated order status: orderId={}, newStatus={}", orderId, status);

        return updatedOrder;
    }

    @Override
    public void cancelOrder(String orderId) {
        Order order = getOrderByOrderId(orderId);

        // Only allow cancellation of pending orders
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new RuntimeException("Cannot cancel order with status: " + order.getStatus());
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setUpdateTime(LocalDateTime.now());
        orderRepository.save(order);

        log.info("Cancelled order: orderId={}", orderId);
    }
}