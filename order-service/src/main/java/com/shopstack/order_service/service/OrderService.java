package com.shopstack.order_service.service;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.shopstack.order_service.client.CatalogClient;
import com.shopstack.order_service.entity.Order;
import com.shopstack.order_service.entity.dto.OrderCreateRequest;
import com.shopstack.order_service.entity.dto.OrderCreatedEvent;
import com.shopstack.order_service.entity.dto.OrderResponse;
import com.shopstack.order_service.entity.enums.OrderStatus;
import com.shopstack.order_service.kafka.OrderEventProducer;
import com.shopstack.order_service.mapper.OrderMapper;
import com.shopstack.order_service.repository.OrderRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CatalogClient catalogClient;
    private final OrderMapper orderMapper;
    private final OrderEventProducer orderEventProducer;

    @CircuitBreaker(name = "catalogCircuit", fallbackMethod = "placeOrderFallback")
    @Retry(name = "catalogRetry")
    public OrderResponse placeOrder(OrderCreateRequest req) {
        var product = catalogClient.getBySku(req.sku());
        BigDecimal unitPrice = product.price();
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(req.quantity()));

        Order order = Order.builder()
                .sku(req.sku())
                .quantity(req.quantity())
                .unitPrice(unitPrice)
                .totalPrice(totalPrice)
                .status(OrderStatus.CONFIRMED)
                .description(req.description())
                .build();

        order = orderRepository.save(order);

        orderEventProducer.publishOrderCreated(
            new OrderCreatedEvent(
                order.getId(),
                order.getSku(),
                order.getQuantity(),
                order.getUnitPrice(),
                order.getTotalPrice(),
                order.getStatus(),
                order.getCreatedAt()
            )
        );

        return orderMapper.toResponse(order);
    }

    public OrderResponse placeOrderFallback(OrderCreateRequest req, Throwable t) {
        BigDecimal unitPrice = Optional.ofNullable(req.requestedUnitPrice()).orElseThrow(
                () -> new RuntimeException("Catalog service unavaialble, and no requestedUnitPrice provided."));

        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(req.quantity()));

        Order order = Order.builder()
                        .sku(req.sku())
                        .quantity(req.quantity())
                        .unitPrice(unitPrice)
                        .totalPrice(totalPrice)
                        .status(OrderStatus.PENDING)
                        .description(req.description())
                        .build();

        order = orderRepository.save(order);
        return orderMapper.toResponse(order);
    }

    public Optional<OrderResponse> getOrder(Long id){
        return orderRepository.findById(id).map(orderMapper::toResponse);
    }


    public Page<OrderResponse> listOrders(String sku, OrderStatus status, Pageable pageable){
        if (sku != null && !sku.isBlank()) {
            return orderRepository.findBySku(sku, pageable).map(orderMapper::toResponse);
        }

        if (status != null) {
            return orderRepository.findByStatus(status, pageable).map(orderMapper::toResponse);
        }
        return orderRepository.findAll(pageable).map(orderMapper::toResponse);
    }
}
