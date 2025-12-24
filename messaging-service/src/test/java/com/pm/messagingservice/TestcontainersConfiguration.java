package com.pm.messagingservice;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.MongoDBContainer;

/**
 * Test configuration with Testcontainers using @ServiceConnection.
 * This automatically configures database connections for integration tests.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    /**
     * MongoDB container with @ServiceConnection for automatic configuration.
     * Spring Boot will automatically configure the MongoClient using this container.
     */
    @Bean
    @ServiceConnection
    MongoDBContainer mongoContainer() {
        return new MongoDBContainer("mongo:7.0")
                .withExposedPorts(27017);
    }
}

