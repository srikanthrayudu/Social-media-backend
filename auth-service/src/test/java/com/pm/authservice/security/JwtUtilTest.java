package com.pm.authservice.security;

import com.pm.authservice.config.AuthProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for JwtUtil.
 *
 * These are pure unit tests that don't require Spring context.
 * They test JWT generation and validation logic directly.
 */
@Tag("unit")
@DisplayName("JwtUtil Unit Tests")
class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        // Create a test AuthProperties with required nested records
        AuthProperties.JwtConfig jwtConfig = new AuthProperties.JwtConfig(
            "test-secret-key-for-testing-purposes-only-must-be-at-least-256-bits-long",
            24  // 24 hours expiration
        );

        // Create the full AuthProperties record with all required fields
        AuthProperties authProperties = new AuthProperties(
            jwtConfig,
            new AuthProperties.EmailVerificationConfig(false, 24),
            new AuthProperties.PasswordConfig(8, 128, true, true, true, true, "!@#$%^&*", 5),
            new AuthProperties.AccountConfig(5, 15, 90),
            new AuthProperties.WebhookConfig("secret", ""),
            new AuthProperties.AuditConfig(true, true, true, 30),
            new AuthProperties.AppConfig("http://localhost:8080"),
            new AuthProperties.SessionConfig(5),
            new AuthProperties.DevConfig(false, "", "", "")
        );

        jwtUtil = new JwtUtil(authProperties);
    }

    @Nested
    @DisplayName("Token Generation")
    class TokenGeneration {

        @Test
        @DisplayName("Should generate valid JWT token")
        void shouldGenerateValidToken() {
            // When
            String token = jwtUtil.generateToken("testuser", 1L);

            // Then
            assertThat(token).isNotNull();
            assertThat(token).isNotEmpty();
            assertThat(token.split("\\.")).hasSize(3); // JWT has 3 parts
        }

        @Test
        @DisplayName("Should generate token with username as subject")
        void shouldGenerateTokenWithUsername() {
            // Given
            String username = "testuser";

            // When
            String token = jwtUtil.generateToken(username, 1L);

            // Then
            String extractedUsername = jwtUtil.validateAndGetUsername(token);
            assertThat(extractedUsername).isEqualTo(username);
        }

        @Test
        @DisplayName("Should generate token without userId")
        void shouldGenerateTokenWithoutUserId() {
            // When
            String token = jwtUtil.generateToken("testuser", null);

            // Then
            assertThat(token).isNotNull();
            String extractedUsername = jwtUtil.validateAndGetUsername(token);
            assertThat(extractedUsername).isEqualTo("testuser");
        }

        @Test
        @DisplayName("Should generate different tokens for different users")
        void shouldGenerateDifferentTokens() {
            // When
            String token1 = jwtUtil.generateToken("user1", 1L);
            String token2 = jwtUtil.generateToken("user2", 2L);

            // Then
            assertThat(token1).isNotEqualTo(token2);
        }
    }

    @Nested
    @DisplayName("Token Validation")
    class TokenValidation {

        @Test
        @DisplayName("Should validate and extract username from valid token")
        void shouldValidateValidToken() {
            // Given
            String username = "validuser";
            String token = jwtUtil.generateToken(username, 1L);

            // When
            String extractedUsername = jwtUtil.validateAndGetUsername(token);

            // Then
            assertThat(extractedUsername).isEqualTo(username);
        }

        @Test
        @DisplayName("Should reject malformed token")
        void shouldRejectMalformedToken() {
            // When & Then
            assertThatThrownBy(() -> jwtUtil.validateAndGetUsername("not.a.valid.token"))
                .isInstanceOf(Exception.class);
        }

        @Test
        @DisplayName("Should reject token with invalid signature")
        void shouldRejectInvalidSignature() {
            // Given - a token signed with a different key
            String tamperedToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9." +
                "eyJzdWIiOiJ0ZXN0dXNlciIsImlhdCI6MTcwMDAwMDAwMCwiZXhwIjo5OTk5OTk5OTk5fQ." +
                "invalid_signature";

            // When & Then
            assertThatThrownBy(() -> jwtUtil.validateAndGetUsername(tamperedToken))
                .isInstanceOf(Exception.class);
        }

        @Test
        @DisplayName("Should reject empty token")
        void shouldRejectEmptyToken() {
            assertThatThrownBy(() -> jwtUtil.validateAndGetUsername(""))
                .isInstanceOf(Exception.class);
        }

        @Test
        @DisplayName("Should reject null token")
        void shouldRejectNullToken() {
            assertThatThrownBy(() -> jwtUtil.validateAndGetUsername(null))
                .isInstanceOf(Exception.class);
        }
    }
}

