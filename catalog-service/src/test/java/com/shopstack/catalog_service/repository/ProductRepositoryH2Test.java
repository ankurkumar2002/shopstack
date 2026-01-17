package com.shopstack.catalog_service.repository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import com.shopstack.catalog_service.entity.Product;
import com.shopstack.catalog_service.entity.enums.ProductStatus;

@DataJpaTest
@ActiveProfiles("h2")
public class ProductRepositoryH2Test {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void save_and_findBySku() {
        Product p = Product.builder()
                       .sku("SKU-H2-01").name("H2 Mouse").brand("Logi").category("Peripherals")
                       .price(new BigDecimal("899.00")).stock(10)
                       .status(ProductStatus.ACTIVE)
                       .build();
        productRepository.save(p);

        Optional<Product> found = productRepository.findBySku("SKU-H2-01");
        assertThat(found).isPresent();
        assertThat(found.get().getBrand()).isEqualTo("Logi");
    }

    @Test
    void findByCategory_pagination(){
        for (int i = 0; i < 12; i++) {
            productRepository.save(Product.builder()
                                .sku("SKU-H2-CAT-" + i).name("Item "+i).brand("Anker")
                                .category("Accessories").price(new BigDecimal("299.00"))
                                .stock(5).status(ProductStatus.ACTIVE).build()
        );
        }
        var page = productRepository.findByCategoryIgnoreCase("Accessories",PageRequest.of(0, 5));
        assertThat(page.getTotalElements()).isEqualTo(12);
        assertThat(page.getContent()).hasSize(5);
    }

    
    
}