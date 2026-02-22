package com.example.grpc;

import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class HelloServiceImplTest {
    private io.grpc.Server server;
    private HelloServiceGrpc.HelloServiceBlockingStub blockingStub;

    @BeforeEach
    public void setUp() throws Exception {
        String serverName = InProcessServerBuilder.generateName();
        server = InProcessServerBuilder.forName(serverName)
                .addService(new HelloServiceImpl())
                .build()
                .start();
        blockingStub = HelloServiceGrpc.newBlockingStub(
                InProcessChannelBuilder.forName(serverName).usePlaintext().build());
    }

    @AfterEach
    public void tearDown() throws Exception {
        server.shutdown();
        server.awaitTermination();
    }

    @Test
    public void testSayHello() {
        assertDoesNotThrow(() -> {
            HelloRequest request = HelloRequest.newBuilder().setName("Test").build();
            blockingStub.sayHello(request);
        });
    }
}
