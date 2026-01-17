package com.shopstack.catalog_service.controller;

import io.zonky.test.db.AutoConfigureEmbeddedDatabase;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.math.BigDecimal;

import org.junit.Test;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.shopstack.catalog_service.entity.Product;
import com.shopstack.catalog_service.entity.enums.ProductStatus;
import com.shopstack.catalog_service.repository.ProductRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("it")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@AutoConfigureEmbeddedDatabase(type = AutoConfigureEmbeddedDatabase.DatabaseType.POSTGRES)
public class ProductControllerEmbeddedPgIT {
    private final MockMvc mockMvc;
    private final ProductRepository productRepository;

    ProductControllerEmbeddedPgIT(MockMvc mockMvc, ProductRepository productRepository){
        this.mockMvc = mockMvc;
        this.productRepository = productRepository;
    }

    @BeforeEach
    void seed(){
        productRepository.deleteAll();
        productRepository.save(Product.builder()
                        .sku("SKU-IT-1001").name("Wireless Mouse")
                        .brand("Logi").category("Peripherals")  
                        .price(new BigDecimal("899.00")).stock(50)
                        .status(ProductStatus.ACTIVE).build());       
    }

    @Test
    void getBySku_returns_data() throws Exception {
        mockMvc.perform(get("/api/v1/products/SKU-IT-1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku", is("SKU-IT-1001")))
                .andExpect(jsonPath("$.brand", is("Logi")));
    }
}