package com.payment.paymentService.service;

public interface WebhookService {
    void processWebhook(String payload, String signature);
}
