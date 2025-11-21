package com.pm.feedservice.domain;

/**
 * Canonical category enum used within feed-service. Values use the tokens provided by the user.
 * This file is intentionally additive to provide a single source of truth for categories.
 */
public enum Category {
    Photography("Photography"),
    Technology("Technology"),
    Travel("Travel"),
    Food("Food"),
    Fashion("Fashion"),
    Gaming("Gaming"),
    Sports("Sports"),
    Health("Health"),
    Education("Education"),
    ArtAndDesign("ArtAndDesign"),
    Business("Business"),
    Music("Music"),
    Science("Science"),
    Politics("Politics"),
    Lifestyle("Lifestyle");

    private final String value;

    Category(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }

    public static Category fromString(String s) {
        if (s == null) return null;
        for (Category c : values()) {
            if (c.value.equalsIgnoreCase(s) || c.name().equalsIgnoreCase(s)) return c;
        }
        return null;
    }
}

