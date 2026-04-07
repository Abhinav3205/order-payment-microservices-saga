package com.payment.paymentService.event;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderCreatedEvent {
    private String orderId;
    private String userId;
    private BigDecimal amount;
}
