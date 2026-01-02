package com.pm.authservice;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Reusable Testcontainers configuration using @ServiceConnection.
 *
 * Spring Boot 4.x / Spring 7 best practices:
 * - Uses @ServiceConnection to automatically configure DataSource
 * - No need for @DynamicPropertySource or manual property wiring
 * - Container lifecycle is managed by Spring Boot
 *
 * Usage patterns:
 *
 * 1. Import in @SpringBootTest:
 *    @SpringBootTest
 *    @Import(TestcontainersConfiguration.class)
 *    class MyIntegrationTest { ... }
 *
 * 2. For slice tests, use static container directly:
 *    @DataJpaTest
 *    @Testcontainers
 *    class MyRepositoryTest {
 *        @Container
 *        @ServiceConnection
 *        static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
 *    }
 *
 * Note: Keep Testcontainers on test classpath only.
 * Do not use in production code.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    /**
     * PostgreSQL container with @ServiceConnection for automatic configuration.
     *
     * Spring Boot automatically extracts connection details:
     * - spring.datasource.url
     * - spring.datasource.username
     * - spring.datasource.password
     * - spring.datasource.driver-class-name
     */
    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgresContainer() {
        return new PostgreSQLContainer<>("postgres:16-alpine")
                .withDatabaseName("auth_test")
                .withUsername("test")
                .withPassword("test");
    }
}

