package com.pm.authservice;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Smoke test to verify the Spring application context loads successfully.
 *
 * Spring Boot 4.x / Spring 7 / Java 25 compliant:
 * - Uses @ServiceConnection for automatic DataSource configuration
 * - Uses @Testcontainers for container lifecycle management
 * - Uses WebEnvironment.MOCK (default) to avoid web server overhead
 */
@Tag("smoke")
@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@DisplayName("Auth Service Application Context Tests")
class AuthServiceApplicationTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("authdb")
        .withUsername("test")
        .withPassword("test");

    @Test
    @DisplayName("Application context should load successfully")
    void contextLoads() {
        // If this test passes, the Spring context loaded successfully
        // including all beans, configurations, and database connections
    }

}
