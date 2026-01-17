package com.shopstack.order_service.client;

import java.math.BigDecimal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "catalogClient", url = "${catalog.base-url}")
public interface CatalogClient {
    @GetMapping("/api/v1/products/{sku}")
    ProductDto getBySku(@PathVariable("sku") String sku);

    record ProductDto(String sku, String name, String brand, String category, BigDecimal price, Integer stock, String status){}
}
