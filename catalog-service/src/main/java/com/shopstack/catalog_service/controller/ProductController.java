package com.shopstack.catalog_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shopstack.catalog_service.entity.dto.PageResponse;
import com.shopstack.catalog_service.entity.dto.ProductCreateRequest;
import com.shopstack.catalog_service.entity.dto.ProductResponse;
import com.shopstack.catalog_service.entity.dto.ProductUpdateRequest;
import com.shopstack.catalog_service.entity.mapper.ProductMapper;
import com.shopstack.catalog_service.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;
    private final ProductMapper mapper;
    

    @GetMapping("/{sku}")
    public ResponseEntity<ProductResponse> get(@PathVariable String sku){
        return ResponseEntity.ok(mapper.toResponse(service.getBySku(sku)));
    }

    @GetMapping
    public PageResponse<ProductResponse> list(
        @RequestParam(required = false) String category,
        @RequestParam(required = false) String name,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) String sort
        
    ){
        var result = service.search(category, null, name, page, size, sort).map(mapper::toResponse);
        return PageResponse.fromPage(result);
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductCreateRequest req){
        var created = service.create(mapper.toEntity(req));
        return ResponseEntity.ok(mapper.toResponse(created));
    }

    @PutMapping("/{sku}")
    public ResponseEntity<ProductResponse> update(
        @PathVariable String sku, @Valid @RequestBody ProductUpdateRequest req
    ){
        var updated = service.update(sku, existing -> mapper.updateEntity(existing, req));
        return ResponseEntity.ok(mapper.toResponse(updated));
    }
    
}
