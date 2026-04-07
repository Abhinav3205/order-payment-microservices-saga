package com.payment.paymentService.service.impl;

import com.payment.paymentService.entity.Payment;
import com.payment.paymentService.entity.PaymentStatus;
import com.payment.paymentService.repository.PaymentRepository;
import com.payment.paymentService.service.KafkaProducerService;
import com.payment.paymentService.service.WebhookService;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookServiceImpl implements WebhookService {

    private final PaymentRepository paymentRepository;
    private final KafkaProducerService kafkaProducerService;

    @Value("${razorpay.webhook-secret}")
    private String webhookSecret;

    @Override
    public void processWebhook(String payload, String signature) {

        try {
            // 🔐 Verify signature
            Utils.verifyWebhookSignature(payload, signature, webhookSecret);

            JSONObject json = new JSONObject(payload);

            String event = json.getString("event");

            String razorpayOrderId = json
                    .getJSONObject("payload")
                    .getJSONObject("payment")
                    .getJSONObject("entity")
                    .getString("order_id");

            Payment payment = paymentRepository
                    .findByRazorpayOrderId(razorpayOrderId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            // 🔁 Idempotency check
            if (payment.getStatus() != PaymentStatus.CREATED) {
                log.warn("Already processed payment for orderId: {}", payment.getOrderId());
                return;
            }

            if ("payment.captured".equals(event)) {

                payment.setStatus(PaymentStatus.SUCCESS);
                paymentRepository.save(payment);

                kafkaProducerService.publishPaymentSuccess(payment.getOrderId());

                log.info("Payment SUCCESS for orderId: {}", payment.getOrderId());

            } else if ("payment.failed".equals(event)) {

                payment.setStatus(PaymentStatus.FAILED);
                paymentRepository.save(payment);

                kafkaProducerService.publishPaymentFailed(payment.getOrderId());

                log.info("Payment FAILED for orderId: {}", payment.getOrderId());
            }

        } catch (Exception e) {
            log.error("Webhook processing failed", e);
            throw new RuntimeException(e);
        }
    }
}