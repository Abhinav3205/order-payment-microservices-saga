package com.payment.paymentService.service;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishPaymentSuccess(String orderId) {
        kafkaTemplate.send("payment-success", orderId);
    }

    public void publishPaymentFailed(String orderId) {
        kafkaTemplate.send("payment-failed", orderId);
    }
}