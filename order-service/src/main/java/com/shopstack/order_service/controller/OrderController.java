package com.shopstack.order_service.controller;

import java.net.URI;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shopstack.order_service.entity.dto.OrderCreateRequest;
import com.shopstack.order_service.entity.dto.OrderResponse;
import com.shopstack.order_service.entity.enums.OrderStatus;
import com.shopstack.order_service.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> place(@Valid @RequestBody OrderCreateRequest req){
        OrderResponse resp = orderService.placeOrder(req);
        return ResponseEntity.created(URI.create("/api/v1/orders/"+resp.id())).body(resp);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> get(@PathVariable Long id){
        return orderService.getOrder(id)
                        .map(ResponseEntity::ok)
                        .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public Page<OrderResponse> list(@RequestParam(required = false) String sku,
                                    @RequestParam(required = false) OrderStatus status,
                                    @ParameterObject Pageable pageable
                                    ){
        return orderService.listOrders(sku, status, pageable);
    }
}
