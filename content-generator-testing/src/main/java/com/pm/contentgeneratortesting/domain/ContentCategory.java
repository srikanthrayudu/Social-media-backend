package com.pm.contentgeneratortesting.domain;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Centralized category definitions for the social media platform.
 * These 15 categories are used across all services for content classification.
 */
public enum ContentCategory {

    // Main Categories (15 total)
    TECH("Tech", "Technology, Programming, Software, AI"),
    MUSIC("Music", "Songs, Artists, Concerts, Music Videos"),
    SPORTS("Sports", "Football, Basketball, Cricket, Olympics"),
    GAMING("Gaming", "Video Games, eSports, Game Reviews"),
    COMEDY("Comedy", "Funny Videos, Stand-up, Pranks"),
    NEWS("News", "Current Events, Breaking News, Updates"),
    EDUCATION("Education", "Tutorials, Learning, How-to"),
    FOOD("Food", "Cooking, Recipes, Restaurant Reviews"),
    TRAVEL("Travel", "Tourism, Destinations, Travel Tips"),
    FITNESS("Fitness", "Workouts, Health, Wellness, Yoga"),
    FASHION("Fashion", "Style, Trends, Beauty, Makeup"),
    ART("Art", "Painting, Drawing, Creative Arts"),
    BUSINESS("Business", "Entrepreneurship, Finance, Startups"),
    LIFESTYLE("Lifestyle", "Daily Life, Vlogs, Personal Stories"),
    ENTERTAINMENT("Entertainment", "Movies, TV Shows, Celebrity News");

    private final String displayName;
    private final String description;

    ContentCategory(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Get all category names as a list
     */
    public static List<String> getAllCategoryNames() {
        return Arrays.stream(values())
                .map(ContentCategory::getDisplayName)
                .collect(Collectors.toList());
    }

    /**
     * Get all categories as array
     */
    public static String[] getAllCategoryNamesArray() {
        return Arrays.stream(values())
                .map(ContentCategory::getDisplayName)
                .toArray(String[]::new);
    }

    /**
     * Get random category name
     */
    public static String getRandomCategoryName() {
        ContentCategory[] categories = values();
        int randomIndex = (int) (Math.random() * categories.length);
        return categories[randomIndex].getDisplayName();
    }

    /**
     * Get category by display name (case-insensitive)
     */
    public static ContentCategory fromDisplayName(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            return null;
        }

        return Arrays.stream(values())
                .filter(cat -> cat.displayName.equalsIgnoreCase(displayName.trim()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Validate if a category name is valid
     */
    public static boolean isValidCategory(String categoryName) {
        return fromDisplayName(categoryName) != null;
    }

    @Override
    public String toString() {
        return displayName;
    }
}

