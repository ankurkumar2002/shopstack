package com.shopstack.catalog_service.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import org.springframework.test.context.ActiveProfiles;

import com.shopstack.catalog_service.entity.Product;
import com.shopstack.catalog_service.entity.enums.ProductStatus;

import io.zonky.test.db.AutoConfigureEmbeddedDatabase;

@DataJpaTest
@ActiveProfiles("it")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@AutoConfigureEmbeddedDatabase(type = AutoConfigureEmbeddedDatabase.DatabaseType.POSTGRES)
public class ProductRepositoryEmbeddedPgIT {
    private final ProductRepository productRepository;

    ProductRepositoryEmbeddedPgIT(ProductRepository productRepository){
        this.productRepository = productRepository;
    }

    @Test
    void numericPrice_and_uniqueSku_work_on_postgres() {
        Product p1 = Product.builder()
                            .sku("SKU-UNIQ-01").name("Item 1").brand("Brand")
                            .category("Accessories").price(new BigDecimal("199.99"))
                            .stock(10).status(ProductStatus.ACTIVE).build();

        productRepository.save(p1);

        var found = productRepository.findBySku("SKU-UNIQ-01");
        assertThat(found).isPresent();
        assertThat(found.get().getPrice()).isEqualByComparingTo("199.99");
    }
}
