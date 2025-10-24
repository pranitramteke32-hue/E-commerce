package com.example.orderprocessing.service;

import java.util.List;
import java.util.Optional;

import com.example.orderprocessing.entity.Order;
import com.example.orderprocessing.entity.OrderStatus;

public interface OrderService {
    Order createOrder(Order order);
    Optional<Order> getOrder(String orderId);
    List<Order> listOrders(Optional<OrderStatus> status);
    Order updateStatus(String orderId, OrderStatus newStatus);
    Order cancelOrder(String orderId);
    void processPendingOrders();
}
