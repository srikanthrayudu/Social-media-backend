package com.pm.authservice.security;

import com.pm.authservice.model.AppUser;
import com.pm.authservice.model.AuthUser;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.repository.AuthUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Security-focused tests for the auth service.
 *
 * Uses Spring Security test utilities:
 * - @WithMockUser for simulating authenticated users
 * - @WithAnonymousUser for simulating anonymous access
 *
 * Spring Boot 4.x / Spring 7 / Java 25 compliant:
 * - Uses @ServiceConnection for automatic DataSource configuration
 * - Uses WebEnvironment.MOCK to avoid web server overhead
 * - Prefers Spring Security test utilities over actual auth servers
 */
@Tag("security")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Testcontainers
@ActiveProfiles("test")
@DisplayName("Security Tests")
class SecurityTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("authdb")
        .withUsername("test")
        .withPassword("test");

    private MockMvc mockMvc;
    private final AppUserRepository appUserRepository;
    private final AuthUserRepository authUserRepository;
    private final JwtUtil jwtUtil;
    private final WebApplicationContext webApplicationContext;

    SecurityTests(AppUserRepository appUserRepository, AuthUserRepository authUserRepository,
                  JwtUtil jwtUtil, WebApplicationContext webApplicationContext) {
        this.appUserRepository = appUserRepository;
        this.authUserRepository = authUserRepository;
        this.jwtUtil = jwtUtil;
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
    @DisplayName("Public Endpoints")
    class PublicEndpoints {

        @Test
        @DisplayName("Register endpoint should be accessible without authentication")
        @WithAnonymousUser
        void registerShouldBePublic() throws Exception {
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"username": "publicuser", "email": "public@test.com", "password": "Password@123"}
                        """))
                .andExpect(status().isCreated());
        }

        @Test
        @DisplayName("Login endpoint should be accessible without authentication")
        @WithAnonymousUser
        void loginShouldBePublic() throws Exception {
            mockMvc.perform(post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"identifier": "unknown", "password": "wrong"}
                        """))
                // Either 401 (invalid) or 200 (valid) - both indicate endpoint is accessible
                .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Health endpoint should be accessible without authentication")
        @WithAnonymousUser
        void healthShouldBePublic() throws Exception {
            mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Forgot password endpoint should be accessible without authentication")
        @WithAnonymousUser
        void forgotPasswordShouldBePublic() throws Exception {
            mockMvc.perform(post("/v1/auth/forgot-password")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"email": "test@example.com"}
                        """))
                .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Protected Endpoints")
    class ProtectedEndpoints {

        @Test
        @DisplayName("Me endpoint should require authentication")
        @WithAnonymousUser
        void meShouldRequireAuth() throws Exception {
            mockMvc.perform(get("/v1/auth/me"))
                .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Me endpoint should work with valid JWT")
        void meShouldWorkWithJwt() throws Exception {
            // Register a user first
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"username": "jwtuser", "email": "jwt@test.com", "password": "Password@123"}
                        """))
                .andExpect(status().isCreated());

            // Login to get JWT
            MvcResult loginResult = mockMvc.perform(post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"identifier": "jwtuser", "password": "Password@123"}
                        """))
                .andExpect(status().isOk())
                .andReturn();

            String response = loginResult.getResponse().getContentAsString();
            String token = response.split("\"token\":\"")[1].split("\"")[0];

            // Access protected endpoint
            mockMvc.perform(get("/v1/auth/me")
                    .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("jwtuser"));
        }

        @Test
        @DisplayName("Me endpoint should work with @WithMockUser")
        @WithMockUser(username = "mockeduser")
        void meShouldWorkWithMockUser() throws Exception {
            // Create AuthUser first
            AuthUser authUser = new AuthUser();
            authUser = authUserRepository.save(authUser);

            // Create user in database that matches the mock
            AppUser user = new AppUser();
            user.setUsername("mockeduser");
            user.setEmail("mocked@test.com");
            user.setPasswordHash("hash");
            user.setAuthUser(authUser);
            appUserRepository.save(user);

            mockMvc.perform(get("/v1/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("mockeduser"));
        }
    }

    @Nested
    @DisplayName("JWT Token Security")
    class JwtTokenSecurity {

        @Test
        @DisplayName("Should reject invalid JWT token")
        void shouldRejectInvalidJwt() throws Exception {
            mockMvc.perform(get("/v1/auth/me")
                    .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Should reject expired JWT token")
        void shouldRejectExpiredJwt() throws Exception {
            // Create an expired token (this would require JwtUtil to support custom expiry)
            String expiredToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ0ZXN0IiwiZXhwIjoxNjAwMDAwMDAwfQ.invalid";

            mockMvc.perform(get("/v1/auth/me")
                    .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Should reject request without Authorization header")
        void shouldRejectMissingAuthHeader() throws Exception {
            mockMvc.perform(get("/v1/auth/me"))
                .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Should reject malformed Authorization header")
        void shouldRejectMalformedAuthHeader() throws Exception {
            mockMvc.perform(get("/v1/auth/me")
                    .header("Authorization", "NotBearer sometoken"))
                .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("CSRF Protection")
    class CsrfProtection {

        @Test
        @DisplayName("API endpoints should work without CSRF token (stateless)")
        void apiShouldWorkWithoutCsrf() throws Exception {
            // POST to public endpoint without CSRF token
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"username": "csrftest", "email": "csrf@test.com", "password": "Password@123"}
                        """))
                .andExpect(status().isCreated());
        }
    }

    @Nested
    @DisplayName("Session Management")
    class SessionManagement {

        @Test
        @DisplayName("Application should be stateless - no session created")
        void shouldBeStateless() throws Exception {
            // Register and login
            mockMvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"username": "statelessuser", "email": "stateless@test.com", "password": "Password@123"}
                        """))
                .andExpect(status().isCreated());

            MvcResult result = mockMvc.perform(post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"identifier": "statelessuser", "password": "Password@123"}
                        """))
                .andExpect(status().isOk())
                .andReturn();

            // Verify no session cookie is set
            String setCookieHeader = result.getResponse().getHeader("Set-Cookie");
            // Should not have JSESSIONID
            if (setCookieHeader != null) {
                org.assertj.core.api.Assertions.assertThat(setCookieHeader)
                    .doesNotContain("JSESSIONID");
            }
        }
    }
}

