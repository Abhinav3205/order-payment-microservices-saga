package com.order.orderService.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateOrderRequest {

    @NotNull
    private String userId;

    @NotNull
    @Positive
    private BigDecimal amount;
}