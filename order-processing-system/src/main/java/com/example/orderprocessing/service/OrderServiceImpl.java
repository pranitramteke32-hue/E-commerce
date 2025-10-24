package com.example.orderprocessing.service;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.orderprocessing.entity.Order;
import com.example.orderprocessing.entity.OrderItem;
import com.example.orderprocessing.entity.OrderStatus;
import com.example.orderprocessing.repository.OrderRepository;
import java.util.List;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository repo;

    public OrderServiceImpl(OrderRepository repo) {
        this.repo = repo;
    }

    @Override
    public Order createOrder(Order order) {
        order.recalcTotal();
        order.setStatus(OrderStatus.PENDING);
        for (OrderItem item : order.getItems()) {
            item.setOrder(order);
        }
        return repo.save(order);
    }

    @Override
    public Optional<Order> getOrder(String orderId) {
        return repo.findById(orderId);
    }

    @Override
    public List<Order> listOrders(Optional<OrderStatus> status) {
        return status.map(repo::findByStatus).orElseGet(repo::findAll);
    }

    @Override
    public Order updateStatus(String orderId, OrderStatus newStatus) {
        Order order = repo.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if (order.getStatus() == OrderStatus.CANCELED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot modify a finalized order");
        }
        order.setStatus(newStatus);
        return repo.save(order);
    }

    @Override
    public Order cancelOrder(String orderId) {
        Order order = repo.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PENDING orders can be canceled");
        }

        order.setStatus(OrderStatus.CANCELED);
        return repo.save(order);
    }

    @Override
    public void processPendingOrders() {
        List<Order> pending = repo.findByStatus(OrderStatus.PENDING);
        for (Order o : pending) {
            o.setStatus(OrderStatus.PROCESSING);
        }
        repo.saveAll(pending);
    }
}
