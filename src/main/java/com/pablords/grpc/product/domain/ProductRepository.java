package com.pablords.grpc.product.domain;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Repository;

@Repository
public class ProductRepository {

    private final ConcurrentMap<String, ProductModel> storage = new ConcurrentHashMap<>();

    public Optional<ProductModel> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Collection<ProductModel> findAll() {
        return storage.values();
    }

    public ProductModel save(ProductModel product) {
        String id = (product.id() == null || product.id().isBlank()) ? UUID.randomUUID().toString() : product.id();
        ProductModel stored = new ProductModel(id, product.name(), product.description(), product.price(), product.stock());
        storage.put(id, stored);
        return stored;
    }
}
