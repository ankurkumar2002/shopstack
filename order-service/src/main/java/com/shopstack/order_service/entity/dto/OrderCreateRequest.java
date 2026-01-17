package com.shopstack.order_service.entity.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record OrderCreateRequest(
    @NotBlank String sku,
    @NotNull @Positive Integer quantity,
    @PositiveOrZero BigDecimal requestedUnitPrice,
    String description
) {
    
}
