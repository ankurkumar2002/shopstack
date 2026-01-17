package com.shopstack.order_service;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.shopstack.order_service.entity.dto.OrderCreateRequest;
import com.shopstack.order_service.entity.dto.OrderResponse;
import com.shopstack.order_service.service.OrderService;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import io.zonky.test.db.AutoConfigureEmbeddedDatabase;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = OrderServiceApplication.class)
@ActiveProfiles("it")
@AutoConfigureEmbeddedDatabase(type = AutoConfigureEmbeddedDatabase.DatabaseType.POSTGRES)
public class OrderServiceIT {
    static WireMockServer wm;

    @BeforeAll
    static void setupWireMock() {
        wm = new WireMockServer(8089);
        wm.start();
    }

    @AfterAll
    static void tearDown(){
        wm.stop();
    }

    @Autowired
    OrderService orderService;

    @Test
    void placeOrderAgainstWireMockCatalog(){
        wm.stubFor(get(urlEqualTo("/api/v1/product/SKU-IT"))
            .willReturn(okJson("""
                    {"sku":"SKU-IT","name":"n","brand":"b","category":"c","price":15.75,
                    "stock":100,"status":"ACTIVE"
                }
                    """)));
        
        OrderResponse resp = orderService.placeOrder(new OrderCreateRequest("SKU-IT",2,null,"it"));

        assertThat(resp.unitPrice()).isEqualByComparingTo("15.75");
    }
}
