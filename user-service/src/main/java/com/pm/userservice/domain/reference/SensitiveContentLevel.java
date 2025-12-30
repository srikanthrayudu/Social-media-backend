package com.pm.userservice.domain.reference;

/**
 * SensitiveContentLevel enum for content filtering preferences.
 * Maps to the 'sensitive_content_levels' lookup table.
 */
public enum SensitiveContentLevel {
    LESS("Less", "Show less sensitive content"),
    STANDARD("Standard", "Default content filtering"),
    MORE("More", "Show more content with warnings");

    private final String displayName;
    private final String description;

    SensitiveContentLevel(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public String getCode() {
        return this.name();
    }
}

