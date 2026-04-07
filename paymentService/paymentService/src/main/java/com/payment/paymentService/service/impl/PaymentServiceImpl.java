package com.payment.paymentService.service.impl;

import com.payment.paymentService.client.RazorpayClientService;
import com.payment.paymentService.entity.Payment;
import com.payment.paymentService.entity.PaymentStatus;
import com.payment.paymentService.event.OrderCreatedEvent;
import com.payment.paymentService.repository.PaymentRepository;
import com.payment.paymentService.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final RazorpayClientService razorpayClientService;

    @Override
    public void createPayment(OrderCreatedEvent event) {

        if (paymentRepository.findByOrderId(event.getOrderId()).isPresent()) {
            log.warn("Payment already exists for orderId: {}", event.getOrderId());
            return;
        }

        try {
            String razorpayOrderId = razorpayClientService.createOrder(event.getAmount());

            Payment payment = Payment.builder()
                    .orderId(event.getOrderId())
                    .amount(event.getAmount())
                    .razorpayOrderId(razorpayOrderId)
                    .status(PaymentStatus.CREATED)
                    .eventId(UUID.randomUUID().toString())
                    .build();

            paymentRepository.save(payment);

            log.info("Payment created with Razorpay orderId: {}", razorpayOrderId);

        } catch (Exception e) {
            log.error("Error creating Razorpay order", e);
            throw new RuntimeException(e);
        }
    }
}