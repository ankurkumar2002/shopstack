package com.shopstack.catalog_service.entity.dto;


import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class ProductUpdateRequest {

    @NotBlank @Size(max = 120)
    private String name;

    @Size(max = 60)
    private String brand;

    @Size(max = 60)
    private String category;

    @NotNull @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal price;

    @NotNull @Min(0)
    private Integer stock;

    @NotNull
    private String status;

    @Size(max = 255)
    private String description;

    @Size(max = 255)
    private String thumbnailUrl;
}
