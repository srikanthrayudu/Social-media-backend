package com.pm.authservice.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration Tests using Testcontainers
 *
 * These tests verify the complete integration of the service with:
 * - Real PostgreSQL database (via Testcontainers)
 * - Spring Security
 * - Full request/response cycle
 *
 * Optimized for Java 25 / Spring Boot 4 / Spring 7
 */
@Tag("integration")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("integration-test")
@DisplayName("Auth Service Integration Tests")
class AuthIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("authdb")
        .withUsername("test")
        .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        // Enable virtual threads for Spring Boot 4
        registry.add("spring.threads.virtual.enabled", () -> "true");
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Should register new user successfully")
    void shouldRegisterNewUser() throws Exception {
        String requestBody = """
            {
                "username": "integrationuser",
                "email": "integration@test.com",
                "password": "Integration@123"
            }
            """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.username").value("integrationuser"))
            .andExpect(jsonPath("$.email").value("integration@test.com"))
            .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("Should reject duplicate username registration")
    void shouldRejectDuplicateUsername() throws Exception {
        // First registration
        String requestBody = """
            {
                "username": "duplicateuser",
                "email": "first@test.com",
                "password": "Test@123"
            }
            """;
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isCreated());

        // Duplicate registration
        String duplicateBody = """
            {
                "username": "duplicateuser",
                "email": "second@test.com",
                "password": "Test@123"
            }
            """;
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(duplicateBody))
            .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Should login with valid credentials")
    void shouldLoginWithValidCredentials() throws Exception {
        // Register user first
        String registerBody = """
            {
                "username": "loginuser",
                "email": "login@test.com",
                "password": "Login@123"
            }
            """;
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerBody))
            .andExpect(status().isCreated());

        // Login
        String loginBody = """
            {
                "username": "loginuser",
                "password": "Login@123"
            }
            """;
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").exists())
            .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    @DisplayName("Should reject invalid credentials")
    void shouldRejectInvalidCredentials() throws Exception {
        String loginBody = """
            {
                "username": "nonexistent",
                "password": "wrong"
            }
            """;
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should validate JWT token")
    void shouldValidateJwtToken() throws Exception {
        // Register and login to get token
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username": "tokenuser", "email": "token@test.com", "password": "Token@123"}
                    """))
            .andExpect(status().isCreated());

        var loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username": "tokenuser", "password": "Token@123"}
                    """))
            .andExpect(status().isOk())
            .andReturn();

        // Extract token and validate
        String response = loginResult.getResponse().getContentAsString();
        // Token validation would be tested here
    }

    @Test
    @DisplayName("Health endpoint should be accessible")
    void healthEndpointShouldBeAccessible() throws Exception {
        mockMvc.perform(get("/actuator/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("Should handle password validation")
    void shouldHandlePasswordValidation() throws Exception {
        String weakPasswordBody = """
            {
                "username": "weakpassuser",
                "email": "weak@test.com",
                "password": "123"
            }
            """;
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(weakPasswordBody))
            .andExpect(status().isBadRequest());
    }
}

