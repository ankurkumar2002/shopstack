package com.shopstack.catalog_service.entity.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class ProductCreateRequest {
    @NotBlank @Size(max = 50)
    private String sku;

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
