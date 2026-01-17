package com.shopstack.order_service;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoBeans;

import com.shopstack.order_service.client.CatalogClient;
import com.shopstack.order_service.entity.dto.OrderCreateRequest;
import com.shopstack.order_service.entity.dto.OrderResponse;
import com.shopstack.order_service.repository.OrderRepository;
import com.shopstack.order_service.service.OrderService;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@ActiveProfiles("test")
class OrderServiceTest {
    @Autowired
    OrderService orderService;

    @Autowired
    OrderRepository orderRepository;

    @MockitoBean
    CatalogClient catalogClient;

    @Test
    void placeOrderUsesCatalogPrice() {
        Mockito.when(catalogClient.getBySku("SKU-001"))
                .thenReturn(
                        new CatalogClient.ProductDto("SKU-001", "n", "b", "c", new BigDecimal("10.00"), 100, "ACTIVE"));

        OrderResponse resp = orderService.placeOrder(new OrderCreateRequest("SKU-001", 3, new BigDecimal(30.00), "test"));

        assertThat(resp.unitPrice()).isEqualByComparingTo("10.00");
        assertThat(resp.totalPrice()).isEqualByComparingTo("30.00");
    }

    @Test
    void fallbackUsesRequestedUnitPrice() {
        Mockito.when(catalogClient.getBySku("SKU-FAIL")).thenThrow(new RuntimeException("catalog down"));

        OrderResponse resp = orderService.placeOrder(
                new OrderCreateRequest("SKU-FAIL", 2, new BigDecimal("5.50"), "fallback"));

        assertThat(resp.unitPrice()).isEqualByComparingTo("5.50");
        assertThat(resp.totalPrice()).isEqualByComparingTo("11.00");
        assertThat(resp.status().name()).isEqualTo("PENDING");

    }
}
