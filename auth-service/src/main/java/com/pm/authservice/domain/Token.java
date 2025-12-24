package com.pm.authservice.domain;

import java.time.Instant;

/**
 * Sealed interface for different token types in the authentication system.
 * Provides type safety and exhaustive pattern matching for token handling.
 */
public sealed interface Token {

    /**
     * JWT authentication token.
     */
    record JwtToken(
            String value,
            Instant issuedAt,
            Instant expiresAt,
            Long userId) implements Token {
    }

    /**
     * Email verification token.
     */
    record EmailVerificationToken(
            String value,
            Instant expiresAt,
            String email) implements Token {
    }

    /**
     * Password reset token.
     */
    record PasswordResetToken(
            String value,
            Instant expiresAt,
            String email) implements Token {
    }

    /**
     * Session token for tracking user sessions.
     */
    record SessionToken(
            String value,
            Long sessionId,
            Instant expiresAt) implements Token {
    }
}
