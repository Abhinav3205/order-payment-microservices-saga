package com.order.orderService.service;


import com.order.orderService.entity.Order;

import java.math.BigDecimal;

public interface OrderService {

    Order createOrder(String userId , BigDecimal amount);


    void handlePaymentSuccess(String orderId);

    void handlePaymentFailure(String orderId);

}
