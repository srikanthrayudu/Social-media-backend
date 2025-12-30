package com.pm.userservice.domain.reference;

/**
 * NotificationType enum representing types of notifications.
 * Maps to the 'notification_types' lookup table.
 */
public enum NotificationType {
    // Push notification types
    LIKES("Likes", NotificationChannel.PUSH),
    COMMENTS("Comments", NotificationChannel.PUSH),
    FOLLOWS("New Followers", NotificationChannel.PUSH),
    MESSAGES("Direct Messages", NotificationChannel.PUSH),
    STORY_VIEWS("Story Views", NotificationChannel.PUSH),
    MENTIONS("Mentions", NotificationChannel.PUSH),

    // Email notification types
    POST_ACTIVITY("Post Activity", NotificationChannel.EMAIL),
    ACCOUNT_ACTIVITY("Account Activity", NotificationChannel.EMAIL),
    MARKETING("Marketing & Updates", NotificationChannel.EMAIL);

    private final String displayName;
    private final NotificationChannel channel;

    NotificationType(String displayName, NotificationChannel channel) {
        this.displayName = displayName;
        this.channel = channel;
    }

    public String getDisplayName() {
        return displayName;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public String getCode() {
        return this.name();
    }

    public enum NotificationChannel {
        PUSH, EMAIL, SMS
    }
}

