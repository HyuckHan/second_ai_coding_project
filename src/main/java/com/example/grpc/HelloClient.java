package com.example.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;

import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class HelloClient {
    private static final Logger logger = Logger.getLogger(HelloClient.class.getName());
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 1000;

    private final ManagedChannel channel;
    private final HelloServiceGrpc.HelloServiceBlockingStub blockingStub;

    public HelloClient(String host, int port) {
        channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
        blockingStub = HelloServiceGrpc.newBlockingStub(channel);
    }

    public void shutdown() throws InterruptedException {
        channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
    }

    public void sayHello(String name) {
        HelloRequest request = HelloRequest.newBuilder().setName(name).build();
        int attempt = 0;
        while (attempt < MAX_RETRIES) {
            try {
                HelloResponse response = blockingStub.sayHello(request);
                System.out.println("Response received from server: " + response.getMessage());
                return;
            } catch (StatusRuntimeException e) {
                attempt++;
                if (e.getStatus().getCode() == io.grpc.Status.Code.UNAVAILABLE) {
                    logger.warning("Attempt " + attempt + "/" + MAX_RETRIES + " failed: " + e.getStatus().getDescription());
                    if (attempt < MAX_RETRIES) {
                        try {
                            Thread.sleep(RETRY_DELAY_MS);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            throw new RuntimeException("Interrupted during retry delay", ie);
                        }
                    }
                } else {
                    throw e;
                }
            }
        }
        System.err.println("Failed to connect to server after " + MAX_RETRIES + " attempts. Is the server running on localhost:50051?");
        throw new RuntimeException("Server unavailable after " + MAX_RETRIES + " retries");
    }

    public static void main(String[] args) throws InterruptedException {
        HelloClient client = new HelloClient("localhost", 50051);
        try {
            client.sayHello("World");
        } finally {
            client.shutdown();
        }
    }
}
