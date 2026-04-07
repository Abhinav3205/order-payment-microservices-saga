package com.payment.paymentService.service;

import com.payment.paymentService.event.OrderCreatedEvent;

public interface PaymentService {
    void createPayment(OrderCreatedEvent event);
}