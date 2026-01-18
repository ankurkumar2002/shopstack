package com.shopstack.notification_service.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record OrderCreatedEvent(
        Long orderId, String sku, Integer quantity,
        BigDecimal unitPrice, BigDecimal totalPrice,
        String status, OffsetDateTime createdAt
    ){}
