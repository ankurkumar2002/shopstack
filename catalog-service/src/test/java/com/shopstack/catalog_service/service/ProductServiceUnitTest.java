package com.shopstack.catalog_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import com.shopstack.catalog_service.entity.Product;
import com.shopstack.catalog_service.entity.enums.ProductStatus;
import com.shopstack.catalog_service.repository.ProductRepository;

public class ProductServiceUnitTest {
    private final ProductRepository productRepository = Mockito.mock(ProductRepository.class);
    private final ProductService productService = new ProductService(productRepository);

    @Test
    void getBySku_found(){
        Product entity = Product.builder().sku("SKU-1001").name("Wireless Mouse").build();
        Mockito.when(productRepository.findBySku("SKU-1001")).thenReturn(Optional.of(entity));

        Product result = productService.getBySku("SKU-1001");
        assertThat(result.getName()).isEqualTo("Wireless Mouse");
    }

    @Test
    void getBySku_notFound_throws(){
        Mockito.when(productRepository.findBySku("SKU-404")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> productService.getBySku("SKU-404"));
    }

    @Test
    void create_saves(){
        Product p = Product.builder()
                        .sku("SKU-NEW").name("New Item").category("Accessories")
                        .price(new BigDecimal("199.00")).stock(20)
                        .status(ProductStatus.ACTIVE)
                        .build();
        
        productService.create(p);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        Mockito.verify(productRepository).save(captor.capture());
        assertThat(captor.getValue().getSku()).isEqualTo("SKU-NEW");
    }

    



}
