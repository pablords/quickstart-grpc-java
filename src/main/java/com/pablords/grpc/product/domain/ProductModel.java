package com.pablords.grpc.product.domain;

public record ProductModel(
        String id,
        String name,
        String description,
        double price,
        int stock
) {
}
