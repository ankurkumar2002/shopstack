package com.shopstack.order_service.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.shopstack.order_service.entity.Order;
import com.shopstack.order_service.entity.enums.OrderStatus;

public interface OrderRepository extends JpaRepository<Order, Long>{        
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
    Page<Order> findBySku(String sku, Pageable pageable);
}
