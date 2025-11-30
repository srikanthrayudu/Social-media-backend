package com.pm.authservice.infrastructure.webhook;

/**
 * Types of authentication events that can be propagated to other services
 */
public enum AuthEventType {
    /**
     * New user registered (needs to be synced to other services)
     */
    USER_REGISTERED,

    /**
     * User account was deleted (GDPR compliance)
     */
    USER_DELETED,

    /**
     * User password was changed
     */
    PASSWORD_CHANGED,

    /**
     * User account was locked (too many failed login attempts)
     */
    ACCOUNT_LOCKED,

    /**
     * User account was unlocked by admin
     */
    ACCOUNT_UNLOCKED,

    /**
     * User account was disabled by admin
     */
    ACCOUNT_DISABLED,

    /**
     * User account was enabled/reactivated
     */
    ACCOUNT_ENABLED,

    /**
     * JWT token was manually revoked
     */
    TOKEN_REVOKED,

    /**
     * All user sessions were terminated
     */
    SESSION_TERMINATED,

    /**
     * User email was verified
     */
    EMAIL_VERIFIED,

    /**
     * User registered (for initial sync)
     */
    USER_REGISTERED
}

