package com.example.orderprocessing.controller;

import com.example.orderprocessing.dto.OrderDTO;
import com.example.orderprocessing.dto.OrderItemDTO;
import com.example.orderprocessing.entity.Order;
import com.example.orderprocessing.entity.OrderItem;
import com.example.orderprocessing.entity.OrderStatus;
import com.example.orderprocessing.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order createOrder(@RequestBody @Valid OrderDTO dto) {
        Order order = new Order();
        for (OrderItemDTO itemDto : dto.getItems()) {
            OrderItem item = new OrderItem(itemDto.getProductId(), itemDto.getQuantity(), itemDto.getPrice());
            order.addItem(item);
        }
        return service.createOrder(order);
    }

    @GetMapping("/{id}")
    public Order getOrder(@PathVariable String id) {
        return service.getOrder(id).orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @GetMapping
    public List<Order> listOrders(@RequestParam(required = false) OrderStatus status) {
        return service.listOrders(Optional.ofNullable(status));
    }

    @PutMapping("/{id}/status")
    public Order updateStatus(@PathVariable String id, @RequestParam OrderStatus status) {
        return service.updateStatus(id, status);
    }

    @PostMapping("/{id}/cancel")
    public Order cancelOrder(@PathVariable String id) {
        return service.cancelOrder(id);
    }
}
