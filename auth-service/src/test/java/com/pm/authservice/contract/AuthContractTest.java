package com.pm.authservice.contract;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Contract Tests - Verify API contracts are maintained
 *
 * These tests ensure that API responses match the expected contract/schema.
 * They act as a safety net against breaking changes in the API.
 *
 * For full consumer-driven contract testing, integrate with:
 * - Spring Cloud Contract
 * - Pact (for cross-language contracts)
 */
@Tag("contract")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("contract-test")
@DisplayName("Auth Service Contract Tests")
class AuthContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Register endpoint should return expected contract")
    void registerEndpointContract() throws Exception {
        String requestBody = """
            {
                "username": "contractuser",
                "email": "contract@test.com",
                "password": "Contract@123"
            }
            """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            // Response status contract
            .andExpect(status().isCreated())
            // Response body contract
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.username").isString())
            .andExpect(jsonPath("$.email").isString())
            .andExpect(jsonPath("$.createdAt").exists())
            // Sensitive fields should not be exposed
            .andExpect(jsonPath("$.password").doesNotExist())
            .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    @DisplayName("Login endpoint should return JWT token contract")
    void loginEndpointContract() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username": "testuser", "password": "Test@123"}
                    """))
            // Can be 200 (success) or 401 (invalid) - both are valid contract responses
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status == 200 || status == 401 : "Expected 200 or 401, got " + status;
            })
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Login success should return proper token structure")
    void loginSuccessTokenContract() throws Exception {
        // Assuming a test user exists
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username": "existing_user", "password": "Correct@123"}
                    """))
            .andExpect(jsonPath("$.token", matchesPattern("^[A-Za-z0-9-_]+\\.[A-Za-z0-9-_]+\\.[A-Za-z0-9-_]+$")))
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.expiresIn").isNumber());
    }

    @Test
    @DisplayName("Error responses should follow error contract")
    void errorResponseContract() throws Exception {
        // Invalid request should return structured error
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))  // Empty body
            .andExpect(status().isBadRequest())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.error").exists())
            .andExpect(jsonPath("$.message").exists())
            .andExpect(jsonPath("$.timestamp").exists())
            .andExpect(jsonPath("$.path").exists());
    }

    @Test
    @DisplayName("Validation errors should include field details")
    void validationErrorContract() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username": "", "email": "invalid", "password": "weak"}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors").isArray())
            .andExpect(jsonPath("$.errors[*].field").exists())
            .andExpect(jsonPath("$.errors[*].message").exists());
    }

    @Test
    @DisplayName("Health endpoint contract")
    void healthEndpointContract() throws Exception {
        mockMvc.perform(get("/actuator/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value(oneOf("UP", "DOWN")))
            .andExpect(jsonPath("$.components").exists());
    }

    @Test
    @DisplayName("Token refresh endpoint contract")
    void tokenRefreshContract() throws Exception {
        mockMvc.perform(post("/api/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"refreshToken": "some-refresh-token"}
                    """))
            // Should return either new token or unauthorized
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status == 200 || status == 401 : "Expected 200 or 401";
            });
    }

    @Test
    @DisplayName("Logout endpoint contract")
    void logoutEndpointContract() throws Exception {
        mockMvc.perform(post("/api/auth/logout")
                .header("Authorization", "Bearer some-token"))
            // Should accept logout request
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status == 200 || status == 204 || status == 401 : "Expected 200, 204, or 401";
            });
    }

    @Test
    @DisplayName("Request headers contract - Content-Type required")
    void contentTypeRequiredContract() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .content("""
                    {"username": "test", "password": "test"}
                    """))
            // Missing Content-Type should be handled
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                assert status == 400 || status == 415 : "Expected 400 or 415";
            });
    }

    @Test
    @DisplayName("Response headers contract")
    void responseHeadersContract() throws Exception {
        mockMvc.perform(get("/actuator/health"))
            .andExpect(header().exists("Content-Type"))
            .andExpect(header().string("Content-Type", containsString("application/json")));
    }
}

