package com.pm.contentviewertesting.dashboard;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents a viewer's category preferences/weights.
 * Used for accuracy analysis - comparing expected feed distribution
 * with actual feed received.
 */
public class ViewerPreferences {

    private String viewerId;
    private String viewerName;
    private Map<String, Double> categoryWeights;
    private String description;

    public ViewerPreferences() {
        this.categoryWeights = new LinkedHashMap<>();
    }

    public ViewerPreferences(String viewerId, String viewerName, Map<String, Double> categoryWeights, String description) {
        this.viewerId = viewerId;
        this.viewerName = viewerName;
        this.categoryWeights = categoryWeights;
        this.description = description;
    }

    /**
     * Create a Tech Enthusiast profile
     */
    public static ViewerPreferences techEnthusiast() {
        Map<String, Double> weights = new LinkedHashMap<>();
        weights.put("Technology", 0.30);
        weights.put("Gaming", 0.20);
        weights.put("Science", 0.15);
        weights.put("Education", 0.15);
        weights.put("Business", 0.10);
        weights.put("Music", 0.05);
        weights.put("Lifestyle", 0.05);
        return new ViewerPreferences("tech-viewer", "Tech Enthusiast", weights,
            "Loves technology, gaming, and science content");
    }

    /**
     * Create an Entertainment Lover profile
     */
    public static ViewerPreferences entertainmentLover() {
        Map<String, Double> weights = new LinkedHashMap<>();
        weights.put("Music", 0.25);
        weights.put("Gaming", 0.20);
        weights.put("Fashion", 0.15);
        weights.put("Lifestyle", 0.15);
        weights.put("ArtAndDesign", 0.10);
        weights.put("Photography", 0.10);
        weights.put("Travel", 0.05);
        return new ViewerPreferences("entertainment-viewer", "Entertainment Lover", weights,
            "Enjoys music, gaming, fashion, and lifestyle content");
    }

    /**
     * Create a Fitness & Wellness profile
     */
    public static ViewerPreferences fitnessWellness() {
        Map<String, Double> weights = new LinkedHashMap<>();
        weights.put("Health", 0.30);
        weights.put("Sports", 0.25);
        weights.put("Food", 0.15);
        weights.put("Lifestyle", 0.15);
        weights.put("Travel", 0.10);
        weights.put("Education", 0.05);
        return new ViewerPreferences("fitness-viewer", "Fitness & Wellness", weights,
            "Focused on health, sports, and healthy lifestyle");
    }

    /**
     * Create a Creative Professional profile
     */
    public static ViewerPreferences creativeProfessional() {
        Map<String, Double> weights = new LinkedHashMap<>();
        weights.put("ArtAndDesign", 0.25);
        weights.put("Photography", 0.20);
        weights.put("Fashion", 0.15);
        weights.put("Music", 0.15);
        weights.put("Technology", 0.10);
        weights.put("Business", 0.10);
        weights.put("Travel", 0.05);
        return new ViewerPreferences("creative-viewer", "Creative Professional", weights,
            "Artists, designers, and creative professionals");
    }

    /**
     * Create an Equal Distribution profile (baseline for comparison)
     */
    public static ViewerPreferences equalDistribution() {
        Map<String, Double> weights = new LinkedHashMap<>();
        String[] categories = {
            "Photography", "Technology", "Travel", "Food", "Fashion",
            "Gaming", "Sports", "Health", "Education", "ArtAndDesign",
            "Business", "Music", "Science", "Politics", "Lifestyle"
        };
        double equalWeight = 1.0 / categories.length;
        for (String cat : categories) {
            weights.put(cat, equalWeight);
        }
        return new ViewerPreferences("equal-viewer", "Equal Distribution", weights,
            "Baseline profile with equal weights across all categories");
    }

    /**
     * Create a News & Current Affairs profile
     */
    public static ViewerPreferences newsCurrentAffairs() {
        Map<String, Double> weights = new LinkedHashMap<>();
        weights.put("Politics", 0.25);
        weights.put("Business", 0.20);
        weights.put("Science", 0.15);
        weights.put("Technology", 0.15);
        weights.put("Education", 0.10);
        weights.put("Health", 0.10);
        weights.put("Lifestyle", 0.05);
        return new ViewerPreferences("news-viewer", "News & Current Affairs", weights,
            "Interested in politics, business, and current events");
    }

    /**
     * Get all predefined viewer profiles
     */
    public static Map<String, ViewerPreferences> getAllProfiles() {
        Map<String, ViewerPreferences> profiles = new LinkedHashMap<>();
        profiles.put("tech", techEnthusiast());
        profiles.put("entertainment", entertainmentLover());
        profiles.put("fitness", fitnessWellness());
        profiles.put("creative", creativeProfessional());
        profiles.put("news", newsCurrentAffairs());
        profiles.put("equal", equalDistribution());
        return profiles;
    }

    // Getters and Setters
    public String getViewerId() { return viewerId; }
    public void setViewerId(String viewerId) { this.viewerId = viewerId; }

    public String getViewerName() { return viewerName; }
    public void setViewerName(String viewerName) { this.viewerName = viewerName; }

    public Map<String, Double> getCategoryWeights() { return categoryWeights; }
    public void setCategoryWeights(Map<String, Double> categoryWeights) { this.categoryWeights = categoryWeights; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    /**
     * Get weight for a specific category
     */
    public double getWeight(String category) {
        return categoryWeights.getOrDefault(category, 0.0);
    }

    /**
     * Calculate expected count for a category given total reels
     */
    public int getExpectedCount(String category, int totalReels) {
        return (int) Math.round(getWeight(category) * totalReels);
    }
}

