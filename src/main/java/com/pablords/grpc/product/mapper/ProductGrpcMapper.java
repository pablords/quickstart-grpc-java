package com.pablords.grpc.product.mapper;

import com.pablords.grpc.product.Product;
import com.pablords.grpc.product.ProductResponse;
import com.pablords.grpc.product.domain.ProductModel;
import org.springframework.stereotype.Component;

@Component
public class ProductGrpcMapper {

    public ProductModel toModel(Product product) {
        return new ProductModel(
                product.getId().isBlank() ? null : product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock()
        );
    }

    public Product toMessage(ProductModel model) {
        return Product.newBuilder()
                .setId(safeString(model.id()))
                .setName(safeString(model.name()))
                .setDescription(safeString(model.description()))
                .setPrice(model.price())
                .setStock(model.stock())
                .build();
    }

    public ProductResponse toResponse(ProductModel model) {
        return ProductResponse.newBuilder()
                .setProduct(toMessage(model))
                .build();
    }

    private String safeString(String value) {
        return value == null ? "" : value;
    }
}
