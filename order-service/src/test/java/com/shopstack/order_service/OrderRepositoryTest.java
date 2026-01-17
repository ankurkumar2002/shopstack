package com.shopstack.order_service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;
import com.shopstack.order_service.entity.Order;
import com.shopstack.order_service.entity.enums.OrderStatus;
import com.shopstack.order_service.repository.OrderRepository;

@DataJpaTest
@ActiveProfiles("test")
public class OrderRepositoryTest {
    @Autowired
    private OrderRepository repo;

    @Test
    void saveAndFind() {
        Order o = Order.builder()
                    .sku("SKU-001")
                    .quantity(2)
                    .unitPrice(new BigDecimal("99.99"))
                    .totalPrice(new BigDecimal("199.98"))
                    .status(OrderStatus.CONFIRMED)
                    .build();
        Order saved = repo.save(o);
        assertThat(saved.getId()).isNotNull();
    }
}
