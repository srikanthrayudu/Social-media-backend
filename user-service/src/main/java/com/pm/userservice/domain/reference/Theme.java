package com.pm.userservice.domain.reference;

/**
 * Theme enum representing UI theme options.
 * Maps to the 'themes' lookup table.
 */
public enum Theme {
    LIGHT("Light"),
    DARK("Dark"),
    AUTO("System Default"),
    HIGH_CONTRAST("High Contrast");

    private final String displayName;

    Theme(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCode() {
        return this.name();
    }
}

