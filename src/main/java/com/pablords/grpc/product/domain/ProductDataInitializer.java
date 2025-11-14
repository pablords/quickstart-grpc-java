package com.pablords.grpc.product.domain;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class ProductDataInitializer {

    private final ProductRepository repository;

    public ProductDataInitializer(ProductRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    void seedProducts() {
        repository.save(new ProductModel(null, "Laptop Pro 16", "High-end laptop for creators", 2999.00, 8));
        repository.save(new ProductModel(null, "Noise Cancelling Headphones", "Over-ear headphones with ANC", 349.90, 25));
        repository.save(new ProductModel(null, "Wireless Mouse", "Ergonomic wireless mouse", 59.90, 120));
    }
}
