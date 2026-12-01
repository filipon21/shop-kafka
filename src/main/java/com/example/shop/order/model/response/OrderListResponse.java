package com.example.shop.order.model.response;

import com.example.shop.order.model.enumeration.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderListResponse(
        String id,
        String customerId,
        OrderStatus status,
        BigDecimal total,
        Instant createdAt
) {
}