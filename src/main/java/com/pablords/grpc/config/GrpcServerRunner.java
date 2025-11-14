package com.pablords.grpc.config;

import io.grpc.BindableService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class GrpcServerRunner implements ApplicationRunner, DisposableBean {

    private static final Logger log = LoggerFactory.getLogger(GrpcServerRunner.class);

    private final Server server;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final ExecutorService awaitTerminationExecutor;

    public GrpcServerRunner(List<BindableService> services, GrpcServerProperties properties) {
        ServerBuilder<?> builder = ServerBuilder.forPort(properties.getPort());
        services.forEach(builder::addService);
        this.server = builder.build();
        this.awaitTerminationExecutor = Executors.newSingleThreadExecutor(new GrpcThreadFactory());
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            server.start();
            running.set(true);
            log.info("gRPC server started on port {}", server.getPort());
        } catch (IOException e) {
            running.set(false);
            throw new IllegalStateException("Failed to start gRPC server", e);
        }

        if (!running.get()) {
            return;
        }

        awaitTerminationExecutor.submit(() -> {
            try {
                server.awaitTermination();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.debug("gRPC awaitTermination interrupted", e);
            } finally {
                if (running.compareAndSet(true, false)) {
                    log.info("gRPC server stopped");
                }
            }
        }
        );
    }

    @Override
    public void destroy() {
        if (running.compareAndSet(true, false)) {
            server.shutdown();
            try {
                if (!server.awaitTermination(5, TimeUnit.SECONDS)) {
                    server.shutdownNow();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                server.shutdownNow();
            }
        } else {
            server.shutdownNow();
        }

        awaitTerminationExecutor.shutdownNow();
    }

    private static final class GrpcThreadFactory implements ThreadFactory {
        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(r, "grpc-server-await");
            thread.setDaemon(false);
            return thread;
        }
    }
}
