package com.pablords.grpc.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "grpc.server")
public class GrpcServerProperties {

    /**
     * Network port used by the embedded gRPC server.
     */
    private int port = 9090;

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }
}
