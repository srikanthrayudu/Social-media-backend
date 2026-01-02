package com.pm.authservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pm.authservice.dto.*;
import com.pm.authservice.model.AppUser;
import com.pm.authservice.model.AuthUser;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.repository.AuthUserRepository;
import com.pm.authservice.service.AuthService;
import com.pm.authservice.service.EmailVerificationService;
import com.pm.authservice.service.PasswordResetOperations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests using @SpringBootTest with real services.
 *
 * These tests verify the controller layer behavior with:
 * - Real Spring context
 * - Real database (via Testcontainers)
 * - Full request/response cycle
 *
 * Spring Boot 4.x / Spring 7 / Java 25 compliant:
 * - Uses manual MockMvc setup with security
 * - Uses @WithMockUser for security tests
 * - Uses @ServiceConnection for database
 */
@Tag("controller")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Testcontainers
@ActiveProfiles("test")
@DisplayName("AuthController Tests")
class AuthControllerWebMvcTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("authdb")
        .withUsername("test")
        .withPassword("test");

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final WebApplicationContext webApplicationContext;
    private final AppUserRepository appUserRepository;

    AuthControllerWebMvcTest(ObjectMapper objectMapper, WebApplicationContext webApplicationContext,
                             AppUserRepository appUserRepository) {
        this.objectMapper = objectMapper;
        this.webApplicationContext = webApplicationContext;
        this.appUserRepository = appUserRepository;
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
    @DisplayName("POST /v1/auth/register")
    class RegisterEndpoint {

        @Test
        @DisplayName("Should register new user successfully")
        void shouldRegisterNewUser() throws Exception {
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"username": "testuser", "password": "Password@123", "email": "test@example.com"}
                        """)
                    .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
        }

        @Test
        @DisplayName("Should reject registration with invalid email")
        void shouldRejectInvalidEmail() throws Exception {
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"username": "testuser", "password": "Password@123", "email": "invalid-email"}
                        """)
                    .with(csrf()))
                .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should reject registration with blank password")
        void shouldRejectBlankPassword() throws Exception {
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"username": "testuser", "password": "", "email": "test@example.com"}
                        """)
                    .with(csrf()))
                .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("POST /v1/auth/login")
    class LoginEndpoint {

        @Test
        @DisplayName("Should login with valid credentials")
        void shouldLoginWithValidCredentials() throws Exception {
            // First register a user
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"username": "loginuser", "password": "Password@123", "email": "login@example.com"}
                        """))
                .andExpect(status().isCreated());

            // Then login
            mockMvc.perform(post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"identifier": "loginuser", "password": "Password@123"}
                        """)
                    .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
        }

        @Test
        @DisplayName("Should reject login for non-existent user")
        void shouldRejectNonExistentUser() throws Exception {
            mockMvc.perform(post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"identifier": "unknown", "password": "Password@123"}
                        """)
                    .with(csrf()))
                .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("GET /v1/auth/me")
    class MeEndpoint {

        @Test
        @DisplayName("Should return 401 when not authenticated")
        void shouldReturn401WhenNotAuthenticated() throws Exception {
            mockMvc.perform(get("/v1/auth/me"))
                .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Should return user info when authenticated with JWT")
        void shouldReturnUserInfoWithJwt() throws Exception {
            // Register and login
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"username": "meuser", "password": "Password@123", "email": "me@example.com"}
                        """))
                .andExpect(status().isCreated());

            var loginResult = mockMvc.perform(post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"identifier": "meuser", "password": "Password@123"}
                        """))
                .andExpect(status().isOk())
                .andReturn();

            String response = loginResult.getResponse().getContentAsString();
            String token = response.split("\"token\":\"")[1].split("\"")[0];

            mockMvc.perform(get("/v1/auth/me")
                    .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("meuser"));
        }
    }

    @Nested
    @DisplayName("POST /v1/auth/forgot-password")
    class ForgotPasswordEndpoint {

        @Test
        @DisplayName("Should accept forgot password request")
        void shouldAcceptForgotPasswordRequest() throws Exception {
            mockMvc.perform(post("/v1/auth/forgot-password")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"email": "test@example.com"}
                        """)
                    .with(csrf()))
                .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("POST /v1/auth/reset-password")
    class ResetPasswordEndpoint {

        @Test
        @DisplayName("Should reject reset with invalid token")
        void shouldRejectInvalidToken() throws Exception {
            mockMvc.perform(post("/v1/auth/reset-password")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"token": "invalid-token", "newPassword": "NewPassword@123"}
                        """)
                    .with(csrf()))
                .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /v1/auth/verify-email")
    class VerifyEmailEndpoint {

        @Test
        @DisplayName("Should return bad request for invalid token")
        void shouldReturnBadRequestForInvalidToken() throws Exception {
            mockMvc.perform(get("/v1/auth/verify-email")
                    .param("token", "invalid-token"))
                .andExpect(status().isBadRequest());
        }
    }
}

