package com.shopstack.catalog_service.entity.dto;

import java.time.Instant;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class ApiError {
    private String error;
    private String message;
    private Instant timestamp;
    private List<String> details;
}
