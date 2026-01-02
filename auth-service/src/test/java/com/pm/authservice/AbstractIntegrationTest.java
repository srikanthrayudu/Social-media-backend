package com.pm.authservice;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;

/**
 * Abstract base class for integration tests that require PostgreSQL.
 *
 * This class provides a shared, reusable Testcontainers PostgreSQL container
 * that is automatically configured using Spring Boot's @ServiceConnection.
 *
 * Spring Boot 4.x / Spring 7 / Java 25 best practices:
 * - Uses @ServiceConnection to automatically configure DataSource
 * - Container is shared across all tests extending this class (faster execution)
 * - No manual @DynamicPropertySource needed
 *
 * Usage:
 * <pre>
 * @SpringBootTest
 * @Testcontainers
 * @ActiveProfiles("test")
 * class MyIntegrationTest extends AbstractIntegrationTest {
 *     // Your tests here - PostgreSQL is automatically available
 * }
 * </pre>
 *
 * For slice tests (@DataJpaTest, @WebMvcTest), declare the container directly
 * in the test class instead of extending this base class.
 */
public abstract class AbstractIntegrationTest {

    /**
     * Shared PostgreSQL container for all integration tests.
     *
     * The @Container annotation ensures proper lifecycle management.
     * The @ServiceConnection annotation tells Spring Boot to extract
     * connection details and apply them to DataSource configuration.
     */
    @Container
    @ServiceConnection
    protected static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("authdb_test")
        .withUsername("test")
        .withPassword("test")
        .withReuse(true); // Enable container reuse for faster tests
}

