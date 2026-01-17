package com.shopstack.catalog_service.service;

import java.util.NoSuchElementException;
import java.util.function.Consumer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopstack.catalog_service.entity.Product;
import com.shopstack.catalog_service.entity.enums.ProductStatus;
import com.shopstack.catalog_service.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public Product getBySku(String sku){
        return productRepository.findBySku(sku)
                    .orElseThrow(() -> new NoSuchElementException("Product not found: " + sku));
    }

    @Transactional
    public Product create(Product p){
        return productRepository.save(p);
    }

    @Transactional
    public Product update(String sku, Consumer<Product> udpater){
        Product existing = getBySku(sku);
        udpater.accept(existing);
        return productRepository.save(existing);
    }

    @Transactional(readOnly = true)
    public Page<Product> search(String category, String status, String name, int page, int size, String sort) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(parseSort(sort)));

        if (category != null && !category.isBlank()) {
            return productRepository.findByCategoryIgnoreCase(category, pageable);
        }

        if (status != null && !status.isBlank()) {
            return productRepository.findByStatus(ProductStatus.valueOf(status), pageable);
        }

        if (name != null && !name.isBlank()) {
            return productRepository.findByNameContainingIgnoreCase(name, pageable);
        }

        return productRepository.findAll(pageable);
    }

    private Sort.Order parseSort(String sort){
        if (sort == null || sort.isBlank()) return new Sort.Order(Sort.Direction.ASC, "name");
        String[] parts = sort.split(",", 2);
        String field = parts[0];
        Sort.Direction dir = (parts. length > 1 && "desc".equalsIgnoreCase(parts[1])) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return new Sort.Order(dir, field); 
    }


}
