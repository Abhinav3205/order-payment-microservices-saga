package com.order.orderService.dto;

import com.order.orderService.entity.OrderStatus;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class OrderResponse {

    private String orderId;
    private String userId;
    private BigDecimal amount;
    private OrderStatus status;
    private LocalDateTime createdAt;
}