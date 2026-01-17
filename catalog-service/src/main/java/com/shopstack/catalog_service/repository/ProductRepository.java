package com.shopstack.catalog_service.repository;

import java.util.Optional;


import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shopstack.catalog_service.entity.Product;
import com.shopstack.catalog_service.entity.enums.ProductStatus;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySku(String sku);

    Page<Product> findByCategoryIgnoreCase(String category, org.springframework.data.domain.Pageable pageable);

    Page<Product> findByStatus(ProductStatus status, org.springframework.data.domain.Pageable pageable);

    Page<Product> findByNameContainingIgnoreCase(String name, org.springframework.data.domain.Pageable pageable);
}
