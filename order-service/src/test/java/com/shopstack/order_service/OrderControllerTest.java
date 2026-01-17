package com.shopstack.order_service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import com.shopstack.order_service.controller.OrderController;
import com.shopstack.order_service.entity.dto.OrderCreateRequest;
import com.shopstack.order_service.entity.dto.OrderResponse;
import com.shopstack.order_service.entity.enums.OrderStatus;
import com.shopstack.order_service.service.OrderService;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = OrderController.class)
@ActiveProfiles("test")
public class OrderControllerTest {
    @Autowired
    private MockMvc mvc;
    @MockitoBean
    OrderService orderService;

    @Test
    void placeOrderEndpoint() throws Exception {
        var resp = new OrderResponse(1L, "SKU-1", 2, new BigDecimal("12.00"),new BigDecimal("24.00"), OrderStatus.CONFIRMED,"description",
                OffsetDateTime.now(), OffsetDateTime.now());

        Mockito.when(orderService.placeOrder(Mockito.any(OrderCreateRequest.class))).thenReturn(resp);

        mvc.perform(post("/api/v1/orders")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                    {"sku":"SKU-1","quantity":2,"requestedUnitPrice":12.00,"description":"d"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.sku").value("SKU-1")).andExpect(jsonPath("$.totalPrice").value(24.00)); 
    }

}
