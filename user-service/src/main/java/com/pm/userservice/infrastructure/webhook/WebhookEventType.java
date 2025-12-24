package com.pm.userservice.infrastructure.webhook;

/**
 * Webhook event types supported by user-service.
 */
public enum WebhookEventType {
    /**
     * Fired when user preferences (category weights, language, theme, etc.) are
     * updated
     */
    USER_PREFERENCES_UPDATED("user.preferences.updated"),

    /**
     * Fired when user category weights are updated (for feed personalization)
     */
    CATEGORY_WEIGHTS_UPDATED("user.category_weights.updated"),

    /**
     * Fired when user profile is updated
     */
    USER_PROFILE_UPDATED("user.profile.updated"),

    /**
     * Fired when user settings are changed
     */
    USER_SETTINGS_UPDATED("user.settings.updated"),

    /**
     * Fired when a new user is created
     */
    USER_CREATED("user.created"),

    /**
     * Fired when user account is deleted/deactivated
     */
    USER_DELETED("user.deleted");

    private final String value;

    WebhookEventType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static WebhookEventType fromValue(String value) {
        for (WebhookEventType type : WebhookEventType.values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return value;
    }
}
