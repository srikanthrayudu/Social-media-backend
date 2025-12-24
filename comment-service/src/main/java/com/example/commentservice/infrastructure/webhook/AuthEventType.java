package com.example.commentservice.infrastructure.webhook;

/**
 * Auth event types received from auth-service
 */
public enum AuthEventType {
    USER_REGISTERED,
    EMAIL_VERIFIED,
    PASSWORD_CHANGED,
    SESSION_TERMINATED,
    TOKEN_REVOKED,
    ACCOUNT_ENABLED,
    ACCOUNT_DISABLED,
    ACCOUNT_LOCKED,
    ACCOUNT_UNLOCKED,
    USER_DELETED
}


