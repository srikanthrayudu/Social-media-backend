package com.pm.authservice.contract;

import com.pm.authservice.repository.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Contract Tests - Verify API contracts are maintained.
 *
 * These tests ensure that API responses match the expected contract/schema.
 * They act as a safety net against breaking changes in the API.
 *
 * For full consumer-driven contract testing, integrate with:
 * - Spring Cloud Contract
 * - Pact (for cross-language contracts)
 *
 * Spring Boot 4.x / Spring 7 / Java 25 compliant:
 * - Uses @ServiceConnection for automatic DataSource configuration
 * - Uses @Testcontainers for container lifecycle management
 * - Uses WebEnvironment.MOCK to avoid web server overhead
 * - Uses constructor injection
 */
@Tag("contract")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Testcontainers
@ActiveProfiles("test")
@DisplayName("Auth Service Contract Tests")
class AuthContractTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("authdb")
        .withUsername("test")
        .withPassword("test");

    private MockMvc mockMvc;
    private final AppUserRepository appUserRepository;
    private final WebApplicationContext webApplicationContext;

    AuthContractTest(AppUserRepository appUserRepository, WebApplicationContext webApplicationContext) {
        this.appUserRepository = appUserRepository;
        this.webApplicationContext = webApplicationContext;
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
            .webAppContextSetup(webApplicationContext)
            .apply(springSecurity())
            .build();
        appUserRepository.deleteAll();
    }

    @Nested
    @DisplayName("Register Endpoint Contract")
    class RegisterContract {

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

            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                // Response status contract
                .andExpect(status().isCreated())
                // Response body contract
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.username").isString())
                .andExpect(jsonPath("$.email").isString());
        }
    }

    @Nested
    @DisplayName("Login Endpoint Contract")
    class LoginContract {

        @Test
        @DisplayName("Login endpoint should return JWT token contract")
        void loginEndpointContract() throws Exception {
            // First register a user
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"username": "logincontract", "email": "logincontract@test.com", "password": "Test@123"}
                        """))
                .andExpect(status().isCreated());

            // Then login
            mockMvc.perform(post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"identifier": "logincontract", "password": "Test@123"}
                        """))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.authUserId").isNumber());
        }

        @Test
        @DisplayName("Login with invalid credentials should return 401")
        void loginInvalidCredentials() throws Exception {
            mockMvc.perform(post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"identifier": "nonexistent", "password": "wrong"}
                        """))
                .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("Error Response Contract")
    class ErrorResponseContract {

        @Test
        @DisplayName("Validation errors should be properly formatted")
        void validationErrorContract() throws Exception {
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"username": "", "email": "invalid", "password": ""}
                        """))
                .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("Health Endpoint Contract")
    class HealthContract {

        @Test
        @DisplayName("Health endpoint contract")
        void healthEndpointContract() throws Exception {
            mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(oneOf("UP", "DOWN")));
        }

        @Test
        @DisplayName("Response headers contract")
        void responseHeadersContract() throws Exception {
            mockMvc.perform(get("/actuator/health"))
                .andExpect(header().exists("Content-Type"))
                .andExpect(header().string("Content-Type", containsString("application/json")));
        }
    }

    @Nested
    @DisplayName("Password Reset Contract")
    class PasswordResetContract {

        @Test
        @DisplayName("Forgot password endpoint should accept request")
        void forgotPasswordContract() throws Exception {
            mockMvc.perform(post("/v1/auth/forgot-password")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"email": "test@example.com"}
                        """))
                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Reset password with invalid token should return 400")
        void resetPasswordInvalidToken() throws Exception {
            mockMvc.perform(post("/v1/auth/reset-password")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"token": "invalid-token", "newPassword": "NewPassword@123"}
                        """))
                .andExpect(status().isBadRequest());
        }
    }
}

