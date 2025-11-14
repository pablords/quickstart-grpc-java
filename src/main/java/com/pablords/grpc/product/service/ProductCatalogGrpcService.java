package com.pablords.grpc.product.service;

import com.pablords.grpc.product.CreateProductRequest;
import com.pablords.grpc.product.GetProductRequest;
import com.pablords.grpc.product.ListProductsRequest;
import com.pablords.grpc.product.ProductCatalogServiceGrpc;
import com.pablords.grpc.product.ProductResponse;
import com.pablords.grpc.product.domain.ProductModel;
import com.pablords.grpc.product.domain.ProductRepository;
import com.pablords.grpc.product.mapper.ProductGrpcMapper;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ProductCatalogGrpcService extends ProductCatalogServiceGrpc.ProductCatalogServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(ProductCatalogGrpcService.class);

    private final ProductRepository repository;
    private final ProductGrpcMapper mapper;

    public ProductCatalogGrpcService(ProductRepository repository, ProductGrpcMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public void getProductById(GetProductRequest request, StreamObserver<ProductResponse> responseObserver) {
        if (request.getId().isBlank()) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Product id must not be blank")
                    .asRuntimeException());
            return;
        }

        repository.findById(request.getId())
                .map(mapper::toResponse)
                .ifPresentOrElse(response -> {
                    responseObserver.onNext(response);
                    responseObserver.onCompleted();
                }, () -> responseObserver.onError(Status.NOT_FOUND
                        .withDescription(String.format("Product %s not found", request.getId()))
                        .asRuntimeException()));
    }

    @Override
    public void listProducts(ListProductsRequest request, StreamObserver<ProductResponse> responseObserver) {
        repository.findAll().stream()
                .map(mapper::toResponse)
                .forEach(responseObserver::onNext);
        responseObserver.onCompleted();
    }

    @Override
    public void createProduct(CreateProductRequest request, StreamObserver<ProductResponse> responseObserver) {
        if (!request.hasProduct()) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Product payload is required")
                    .asRuntimeException());
            return;
        }

        ProductModel saved = repository.save(mapper.toModel(request.getProduct()));
        ProductResponse response = mapper.toResponse(saved);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
        log.info("Product {} created via gRPC", saved.id());
    }
}
