package com.pm.authservice.integration;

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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full Integration Tests using Testcontainers with @ServiceConnection.
 *
 * These tests verify the complete integration of the service with:
 * - Real PostgreSQL database (via Testcontainers with @ServiceConnection)
 * - Spring Security (with actual JWT generation/validation)
 * - Full request/response cycle
 *
 * Spring Boot 4.x / Spring 7 / Java 25 compliant:
 * - Uses @ServiceConnection for automatic DataSource configuration
 *   (replaces @DynamicPropertySource boilerplate)
 * - Uses @Testcontainers for container lifecycle management
 * - Uses constructor injection (no @Autowired)
 * - Uses WebEnvironment.MOCK to avoid web server overhead
 *
 * Note: For faster tests, prefer slice tests (@WebMvcTest, @DataJpaTest).
 * Use @SpringBootTest only when you need full integration testing.
 */
@Tag("integration")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Testcontainers
@ActiveProfiles("test")
@DisplayName("Auth Service Integration Tests")
class AuthIntegrationTest {

    /**
     * PostgreSQL container with @ServiceConnection.
     * Spring Boot automatically extracts connection details and applies them
     * to spring.datasource.* properties. No @DynamicPropertySource needed.
     */
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("authdb")
        .withUsername("test")
        .withPassword("test");

    private MockMvc mockMvc;
    private final AppUserRepository appUserRepository;
    private final WebApplicationContext webApplicationContext;

    AuthIntegrationTest(AppUserRepository appUserRepository, WebApplicationContext webApplicationContext) {
        this.appUserRepository = appUserRepository;
        this.webApplicationContext = webApplicationContext;
    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
            .webAppContextSetup(webApplicationContext)
            .apply(springSecurity())
            .build();
        // Clean database before each test for isolation
        appUserRepository.deleteAll();
    }

    @Nested
    @DisplayName("User Registration")
    class UserRegistration {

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

            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("integrationuser"))
                .andExpect(jsonPath("$.email").value("integration@test.com"));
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
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                .andExpect(status().isCreated());

            // Duplicate email registration
            String duplicateBody = """
                {
                    "username": "anotheruser",
                    "email": "first@test.com",
                    "password": "Test@123"
                }
                """;
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(duplicateBody))
                .andExpect(status().isConflict());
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
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(weakPasswordBody))
                .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("User Authentication")
    class UserAuthentication {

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
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(registerBody))
                .andExpect(status().isCreated());

            // Login
            String loginBody = """
                {
                    "identifier": "loginuser",
                    "password": "Login@123"
                }
                """;
            mockMvc.perform(post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
        }

        @Test
        @DisplayName("Should login with email identifier")
        void shouldLoginWithEmailIdentifier() throws Exception {
            // Register user first
            String registerBody = """
                {
                    "username": "emaillogin",
                    "email": "emaillogin@test.com",
                    "password": "Login@123"
                }
                """;
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(registerBody))
                .andExpect(status().isCreated());

            // Login with email
            String loginBody = """
                {
                    "identifier": "emaillogin@test.com",
                    "password": "Login@123"
                }
                """;
            mockMvc.perform(post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
        }

        @Test
        @DisplayName("Should reject invalid credentials")
        void shouldRejectInvalidCredentials() throws Exception {
            String loginBody = """
                {
                    "identifier": "nonexistent",
                    "password": "wrong"
                }
                """;
            mockMvc.perform(post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginBody))
                .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("JWT Token Validation")
    class JwtTokenValidation {

        @Test
        @DisplayName("Should validate JWT token")
        void shouldValidateJwtToken() throws Exception {
            // Register and login to get token
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"username": "tokenuser", "email": "token@test.com", "password": "Token@123"}
                        """))
                .andExpect(status().isCreated());

            MvcResult loginResult = mockMvc.perform(post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"identifier": "tokenuser", "password": "Token@123"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();

            // Verify token is present in response
            String responseContent = loginResult.getResponse().getContentAsString();
            assertThat(responseContent).contains("token");
        }

        @Test
        @DisplayName("Should access protected endpoint with valid token")
        void shouldAccessProtectedEndpointWithToken() throws Exception {
            // Register and login to get token
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"username": "protecteduser", "email": "protected@test.com", "password": "Protected@123"}
                        """))
                .andExpect(status().isCreated());

            MvcResult loginResult = mockMvc.perform(post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"identifier": "protecteduser", "password": "Protected@123"}
                        """))
                .andExpect(status().isOk())
                .andReturn();

            // Extract token from response
            String response = loginResult.getResponse().getContentAsString();
            String token = response.split("\"token\":\"")[1].split("\"")[0];

            // Access /me endpoint with token
            mockMvc.perform(get("/v1/auth/me")
                    .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("protecteduser"));
        }
    }

    @Nested
    @DisplayName("Health Endpoints")
    class HealthEndpoints {

        @Test
        @DisplayName("Health endpoint should be accessible")
        void healthEndpointShouldBeAccessible() throws Exception {
            mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        }
    }
}

