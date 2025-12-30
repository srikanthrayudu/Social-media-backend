package com.pm.userservice.domain.reference;

/**
 * Pronouns enum representing normalized pronoun options.
 * Maps to the 'pronouns' lookup table.
 */
public enum Pronouns {
    HE_HIM("He/Him"),
    SHE_HER("She/Her"),
    THEY_THEM("They/Them"),
    HE_THEY("He/They"),
    SHE_THEY("She/They"),
    CUSTOM("Custom");

    private final String displayName;

    Pronouns(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCode() {
        return this.name();
    }
}

