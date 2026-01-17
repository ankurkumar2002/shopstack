package com.shopstack.catalog_service.controller;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.shopstack.catalog_service.entity.Product;
import com.shopstack.catalog_service.entity.dto.ProductResponse;
import com.shopstack.catalog_service.entity.enums.ProductStatus;
import com.shopstack.catalog_service.entity.mapper.ProductMapper;
import com.shopstack.catalog_service.service.ProductService;

@WebMvcTest(ProductController.class)
@ActiveProfiles("test")
public class ProductControllerPaginationUnitTest {
    
    @Autowired private MockMvc mockMvc;
    @MockitoBean private ProductService productService;
    @MockitoBean private ProductMapper productMapper;

    @Test
    void list_returnsPageResponse() throws Exception{
        Product p = Product.builder()
                        .id(5L).sku("SKU-1005").name("Headphones")
                        .brand("Sony").category("Audio")
                        .price(new BigDecimal("14999.00")).stock(15)
                        .status(ProductStatus.ACTIVE).build();

        ProductResponse r = ProductResponse.builder()
                        .id(5L).sku("SKU-1005").name("Headphones")
                        .brand("Sony").category("Audio")
                        .price(new BigDecimal("14999.00")).stock(15)
                        .status("ACTIVE").build();

        var page = new PageImpl<>(List.of(p), PageRequest.of(0, 1), 10);
        Mockito.when(productService.search(null,null,null,0,1,null)).thenReturn(page);
        Mockito.when(productMapper.toResponse(p)).thenReturn(r);

        mockMvc.perform(get("/api/v1/products?page=0&size=1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].sku", is("SKU-1005")))
            .andExpect(jsonPath("$.page", is(0)))
            .andExpect(jsonPath("$.size", is(1)))
            .andExpect(jsonPath("$.totalElements", is(10)))
            .andExpect(jsonPath("$.totalPages", is(10)))
            .andExpect(jsonPath("$.first", is(true)))
            .andExpect(jsonPath("$.last", is(false)));


    }
}
