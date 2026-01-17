package com.shopstack.catalog_service.entity.dto;


import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String sku;
    private String name;
    private String brand;
    private String category;
    private BigDecimal price;
    private Integer stock;
    private String status;  // enum name
    private String description;
    private String thumbnailUrl;
    private Instant createdAt;
    private Instant updatedAt;
}
