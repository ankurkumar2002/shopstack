package com.shopstack.order_service.entity.dto;

import com.shopstack.order_service.entity.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record OrderCreatedEvent(
    Long orderId,
    String sku,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal totalPrice,
    OrderStatus status,
    OffsetDateTime createdAt
) {}
