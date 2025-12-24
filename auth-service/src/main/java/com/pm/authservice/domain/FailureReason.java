package com.pm.authservice.domain;

/**
 * Enumeration of authentication failure reasons.
 * Used with AuthenticationResult.Failure for type-safe error handling.
 */
public enum FailureReason {
    INVALID_CREDENTIALS,
    USER_NOT_FOUND,
    ACCOUNT_DISABLED,
    INVALID_PASSWORD,
    EMPTY_PASSWORD
}
