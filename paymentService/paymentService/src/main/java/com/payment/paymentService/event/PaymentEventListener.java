package com.payment.paymentService.event;

import com.payment.paymentService.entity.Payment;
import com.payment.paymentService.entity.PaymentStatus;
import com.payment.paymentService.repository.PaymentRepository;
import com.payment.paymentService.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventListener {

    private final PaymentRepository paymentRepository;

    private final PaymentService paymentService;


    @KafkaListener(topics = "order-created", groupId = "payment-group")
    public void handleOrderCreated(OrderCreatedEvent event) {
        paymentService.createPayment(event);
    }
}