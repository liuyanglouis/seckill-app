package com.example.seckill.repository;

import com.example.seckill.model.Order;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class OrderRepository {
    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, Order> ordersByOrderId = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Order save(Order order) {
        if (order.getId() == null) {
            order.setId(idGenerator.getAndIncrement());
            order.setCreateTime(java.time.LocalDateTime.now());
            order.setUpdateTime(java.time.LocalDateTime.now());
        } else {
            order.setUpdateTime(java.time.LocalDateTime.now());
        }
        orders.put(order.getId(), order);
        ordersByOrderId.put(order.getOrderId(), order);
        return order;
    }

    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public Optional<Order> findByOrderId(String orderId) {
        return Optional.ofNullable(ordersByOrderId.get(orderId));
    }

    public List<Order> findAll() {
        return new ArrayList<>(orders.values());
    }

    public void delete(Order order) {
        orders.remove(order.getId());
        ordersByOrderId.remove(order.getOrderId());
    }

    public void deleteById(Long id) {
        Order order = orders.get(id);
        if (order != null) {
            ordersByOrderId.remove(order.getOrderId());
        }
        orders.remove(id);
    }
}