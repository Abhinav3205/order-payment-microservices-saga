package com.order.orderService.repository;

import com.order.orderService.entity.Order;
import com.order.orderService.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface OrderRepository extends JpaRepository<Order , Long> {
    Optional<Order> findByOrderId(String orderId);

    Optional<Order> findByOrderIdAndStatus(String orderId, OrderStatus status);
}
