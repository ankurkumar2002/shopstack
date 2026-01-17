package com.shopstack.catalog_service.controller;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.shopstack.catalog_service.entity.Product;
import com.shopstack.catalog_service.entity.dto.ProductResponse;
import com.shopstack.catalog_service.entity.enums.ProductStatus;
import com.shopstack.catalog_service.entity.mapper.ProductMapper;
import com.shopstack.catalog_service.service.ProductService;

@WebMvcTest(controllers = ProductController.class)
@ActiveProfiles("test")
public class ProductControllerUnitTest {
    @Autowired private MockMvc mockMvc;

    @MockitoBean private ProductService productService;
    @MockitoBean private ProductMapper productMapper;

    @Test
    void getBySku_ok() throws Exception{
        Product entity = Product.builder()
                                .id(1L).sku("SKU-1001").name("Wireless Mouse").brand("Logi")
                                .price(new BigDecimal("899.00")).stock(50)
                                .status(ProductStatus.ACTIVE).build();
        
        ProductResponse resp = ProductResponse.builder()
                                            .id(1L).sku("SKU-1001").name("Wireless Mouse").brand("Logi")
                                            .price(new BigDecimal("899.00")).stock(50)
                                            .status("ACTIVE").build();

        Mockito.when(productService.getBySku("SKU-1001")).thenReturn(entity);
        Mockito.when(productMapper.toResponse(entity)).thenReturn(resp);

        mockMvc.perform(get("/api/v1/products/SKU-1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku", is("SKU-1001")))
                .andExpect(jsonPath("$.brand", is("Logi")));

    }

    @Test
    void getBySku_notFound_returns404() throws Exception{
        Mockito.when(productService.getBySku("SKU-404")).thenThrow(new NoSuchElementException("Product not found"));

        mockMvc.perform(get("/api/v1/products/SKU-404"))
            .andExpect(status().isNotFound());
    }

    @Test
    void create_validationError_missingSku() throws Exception{
        String invalidJson = """
                {
                    "name": "USB-C Cable",
                    "brand": "Anker",
                    "category": "Accessories",
                    "price": 699.00,
                    "stock": 200,
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(post("/api/v1/products")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidJson))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").exists());

    }
}
