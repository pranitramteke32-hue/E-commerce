package com.example.orderprocessing.scheduler;

import com.example.orderprocessing.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderStatusScheduler {

    private static final Logger log = LoggerFactory.getLogger(OrderStatusScheduler.class);
    private final OrderService orderService;

    public OrderStatusScheduler(OrderService orderService) {
        this.orderService = orderService;
    }

    @Scheduled(cron = "0 0/5 * * * *") // every 5 minutes
    public void updatePendingToProcessing() {
        log.info("Running scheduler: updating PENDING → PROCESSING");
        orderService.processPendingOrders();
    }
}
