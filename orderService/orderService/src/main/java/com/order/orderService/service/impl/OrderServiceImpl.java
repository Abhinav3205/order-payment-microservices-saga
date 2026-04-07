package com.order.orderService.service.impl;


import com.order.orderService.entity.Order;
import com.order.orderService.entity.OrderStatus;
import com.order.orderService.event.OrderCreatedEvent;
import com.order.orderService.repository.OrderRepository;
import com.order.orderService.service.KafkaProducerService;
import com.order.orderService.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    private final KafkaProducerService kafkaProducerService;


    @Override
    public Order createOrder(String userId, BigDecimal amount) {
        Order order = Order.builder().userId(userId).amount(amount).build();

        Order savedOrder = orderRepository.save(order);

        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(savedOrder.getOrderId())
                .userId(savedOrder.getUserId())
                .amount(savedOrder.getAmount())
                .build();

        kafkaProducerService.publishOrderCreatedEvent(event);

        log.info("Order created with orderId: {}", savedOrder.getOrderId());
        return savedOrder;
    }

    @Override
    public void handlePaymentSuccess(String orderId) {

        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // ✅ Idempotency check
        if (order.getStatus() == OrderStatus.CONFIRMED) {
            log.warn("Order already confirmed: {}", orderId);
            return;
        }

        // ✅ State transition check
        if (order.getStatus() != OrderStatus.CREATED) {
            log.warn("Invalid state transition for order: {}", orderId);
            return;
        }

        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        log.info("Order CONFIRMED: {}", orderId);
    }

    @Override
    public void handlePaymentFailure(String orderId) {

        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // ✅ Idempotency check
        if (order.getStatus() == OrderStatus.CANCELLED) {
            log.warn("Order already cancelled: {}", orderId);
            return;
        }

        // ✅ State transition check
        if (order.getStatus() != OrderStatus.CREATED) {
            log.warn("Invalid state transition for order: {}", orderId);
            return;
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        log.info("Order CANCELLED: {}", orderId);
    }
}
