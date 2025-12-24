package com.pm.authservice.domain;

/**
 * Sealed interface representing the result of an authentication attempt.
 * Provides type-safe handling of authentication outcomes using Java 25 sealed
 * types.
 * 
 * This enables pattern matching in controllers and eliminates exception-based
 * control flow
 * for expected authentication failures.
 */
public sealed interface AuthenticationResult {

    /**
     * Successful authentication with token and user details.
     */
    record Success(String token, Long userId, String username) implements AuthenticationResult {
    }

    /**
     * Authentication failed for a specific reason.
     */
    record Failure(FailureReason reason, String message) implements AuthenticationResult {
    }

    /**
     * Account is locked due to too many failed attempts.
     */
    record AccountLocked(long remainingSeconds) implements AuthenticationResult {
    }

    /**
     * Email verification required before login.
     */
    record EmailNotVerified(String email) implements AuthenticationResult {
    }

    /**
     * Password has expired and must be reset.
     */
    record PasswordExpired(String username) implements AuthenticationResult {
    }
}
