package com.payment.paymentService.webhook;

import com.payment.paymentService.service.WebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
public class RazorpayWebhookController {

    private final WebhookService webhookService;

    @PostMapping
    public void handleWebhook(
            @RequestHeader("X-Razorpay-Signature") String signature,
            @RequestBody String payload) {

        webhookService.processWebhook(payload, signature);
    }
}