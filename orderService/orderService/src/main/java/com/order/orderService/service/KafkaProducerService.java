package com.order.orderService.service;


import com.order.orderService.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC = "order-created";

    public void publishOrderCreatedEvent(OrderCreatedEvent event) {

        kafkaTemplate.send(TOPIC, event.getOrderId(), event);

        log.info("Published ORDER_CREATED event for orderId: {}", event.getOrderId());
    }
}