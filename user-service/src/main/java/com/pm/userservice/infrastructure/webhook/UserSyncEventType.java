package com.pm.userservice.infrastructure.webhook;

/**
 * User sync event types for webhook notifications
 */
public enum UserSyncEventType {
    /**
     * New user was created
     */
    USER_CREATED,

    /**
     * User profile was updated
     */
    USER_UPDATED,

    /**
     * User preferences/category weights changed
     */
    USER_PREFERENCES_UPDATED,

    /**
     * User avatar/profile picture changed
     */
    USER_AVATAR_UPDATED,

    /**
     * User was activated
     */
    USER_ACTIVATED,

    /**
     * User was deactivated
     */
    USER_DEACTIVATED
}

