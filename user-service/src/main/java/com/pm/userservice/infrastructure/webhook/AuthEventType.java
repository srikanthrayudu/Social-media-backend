package com.pm.userservice.infrastructure.webhook;

/**
 * Auth event types received from auth-service
 * Mirror of auth-service AuthEventType
 */
public enum AuthEventType {
    USER_DELETED,
    PASSWORD_CHANGED,
    ACCOUNT_LOCKED,
    ACCOUNT_UNLOCKED,
    ACCOUNT_DISABLED,
    ACCOUNT_ENABLED,
    TOKEN_REVOKED,
    SESSION_TERMINATED,
    EMAIL_VERIFIED,
    USER_REGISTERED
}

