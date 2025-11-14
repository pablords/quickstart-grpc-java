package com.pablords.grpc.product.service;

import com.pablords.grpc.product.CreateProductRequest;
import com.pablords.grpc.product.GetProductRequest;
import com.pablords.grpc.product.Product;
import com.pablords.grpc.product.ProductCatalogServiceGrpc;
import com.pablords.grpc.product.ProductResponse;
import com.pablords.grpc.product.domain.ProductModel;
import com.pablords.grpc.product.domain.ProductRepository;
import com.pablords.grpc.product.mapper.ProductGrpcMapper;
import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ProductCatalogGrpcServiceTest {

    private final ProductRepository repository = new ProductRepository();
    private final ProductGrpcMapper mapper = new ProductGrpcMapper();

    @Test
    void getProductByIdReturnsSeededProduct() throws Exception {
        ProductModel stored = repository.save(new ProductModel(null, "Streaming Camera", "Camera for live streams", 499.00, 15));
        ProductCatalogGrpcService service = new ProductCatalogGrpcService(repository, mapper);

        String serverName = InProcessServerBuilder.generateName();
        Server server = InProcessServerBuilder.forName(serverName)
                .directExecutor()
                .addService(service)
                .build()
                .start();
        ManagedChannel channel = InProcessChannelBuilder.forName(serverName)
                .directExecutor()
                .build();

        try {
            ProductResponse response = ProductCatalogServiceGrpc.newBlockingStub(channel)
                    .getProductById(GetProductRequest.newBuilder().setId(stored.id()).build());

            assertEquals(stored.name(), response.getProduct().getName());
            assertEquals(stored.price(), response.getProduct().getPrice());
        } finally {
            channel.shutdownNow();
            server.shutdownNow();
        }
    }

    @Test
    void createProductGeneratesIdAndPersists() throws Exception {
        ProductCatalogGrpcService service = new ProductCatalogGrpcService(repository, mapper);

        String serverName = InProcessServerBuilder.generateName();
        Server server = InProcessServerBuilder.forName(serverName)
                .directExecutor()
                .addService(service)
                .build()
                .start();
        ManagedChannel channel = InProcessChannelBuilder.forName(serverName)
                .directExecutor()
                .build();

        try {
            ProductResponse response = ProductCatalogServiceGrpc.newBlockingStub(channel)
                    .createProduct(CreateProductRequest.newBuilder()
                            .setProduct(Product.newBuilder()
                                    .setName("Mechanical Keyboard")
                                    .setDescription("Hot-swappable ANSI keyboard")
                                    .setPrice(189.90)
                                    .setStock(42)
                                    .build())
                            .build());

            assertNotNull(response.getProduct().getId());
            assertFalse(response.getProduct().getId().isBlank());
            assertEquals("Mechanical Keyboard", response.getProduct().getName());
            assertEquals(1, repository.findAll().size());
        } finally {
            channel.shutdownNow();
            server.shutdownNow();
        }
    }
}
