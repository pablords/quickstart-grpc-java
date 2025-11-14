package com.pablords.grpc.config;

import io.grpc.BindableService;
import io.grpc.protobuf.services.ProtoReflectionService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcReflectionConfiguration {

    @Bean
    public BindableService protoReflectionService() {
        return ProtoReflectionService.newInstance();
    }
}
