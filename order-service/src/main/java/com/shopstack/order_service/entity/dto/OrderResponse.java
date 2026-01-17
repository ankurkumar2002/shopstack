package com.shopstack.order_service.entity.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.shopstack.order_service.entity.enums.OrderStatus;

public record OrderResponse(
    
    Long id,
    String sku,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal totalPrice,
    OrderStatus status,
    String description,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {}

