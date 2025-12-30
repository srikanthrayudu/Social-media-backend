package com.pm.userservice.domain.reference;

/**
 * ContentCategory enum representing content categories for feed personalization.
 * Maps to the 'content_categories' lookup table.
 */
public enum ContentCategory {
    PHOTOGRAPHY("Photography"),
    TECHNOLOGY("Technology"),
    TRAVEL("Travel"),
    FOOD("Food & Cooking"),
    FASHION("Fashion & Style"),
    GAMING("Gaming"),
    SPORTS("Sports & Fitness"),
    HEALTH("Health & Wellness"),
    EDUCATION("Education"),
    ART_AND_DESIGN("Art & Design"),
    BUSINESS("Business & Finance"),
    MUSIC("Music"),
    SCIENCE("Science"),
    POLITICS("Politics & News"),
    LIFESTYLE("Lifestyle");

    private final String displayName;

    ContentCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCode() {
        return this.name();
    }

    /**
     * Get default equal weight for all categories (as percentage summing to 100)
     * With 15 categories: 100/15 = 6.6667
     */
    public static double getDefaultWeight() {
        return 100.0 / values().length;
    }

    /**
     * Get total weight that all categories should sum to
     */
    public static double getTotalWeight() {
        return 100.0;
    }
}

