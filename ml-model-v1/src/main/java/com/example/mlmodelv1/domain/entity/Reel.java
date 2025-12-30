package com.example.mlmodelv1.domain.entity;

import java.util.Map;

/**
 * Core domain entity representing a reel/content item.
 * Contains intrinsic properties and business rules.
 */
public class Reel {

    private String id;
    private String title;
    private int views;
    private int likes;
    private double watchTime;
    private int shares;
    private String category;
    private Double score;
    private String description;
    private String creatorId;
    private String mediaUrl;
    private String thumbnailUrl;

    private Reel() {}

    private Reel(Builder builder) {
        this.id = builder.id;
        this.title = builder.title;
        this.views = builder.views;
        this.likes = builder.likes;
        this.watchTime = builder.watchTime;
        this.shares = builder.shares;
        this.category = builder.category;
        this.score = builder.score;
        this.description = builder.description;
        this.creatorId = builder.creatorId;
        this.mediaUrl = builder.mediaUrl;
        this.thumbnailUrl = builder.thumbnailUrl;
    }

    public static Builder builder() {
        return new Builder();
    }

    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public int getViews() { return views; }
    public int getLikes() { return likes; }
    public double getWatchTime() { return watchTime; }
    public int getShares() { return shares; }
    public String getCategory() { return category; }
    public Double getScore() { return score; }
    public String getDescription() { return description; }
    public String getCreatorId() { return creatorId; }
    public String getMediaUrl() { return mediaUrl; }
    public String getThumbnailUrl() { return thumbnailUrl; }

    /**
     * Validate domain invariants.
     * Called after construction to ensure entity is valid.
     * Uses helper method for cleaner validation.
     */
    public void validate() {
        validateNonNegative("Views", views);
        validateNonNegative("Likes", likes);
        validateNonNegative("Watch time", watchTime);
        validateNonNegative("Shares", shares);
    }

    private void validateNonNegative(String field, double value) {
        if (value < 0) {
            throw new IllegalArgumentException("%s cannot be negative".formatted(field));
        }
    }

    /**
     * Business rule: Assign ranking score to the reel.
     */
    public void assignScore(double score) {
        this.score = score;
    }

    /**
     * Return key engagement metrics as a map.
     */
    public Map<String, Number> getEngagementMetrics() {
        return Map.of(
            "views", views,
            "likes", likes,
            "watchTime", watchTime,
            "shares", shares
        );
    }

    /**
     * Calculate engagement rate.
     */
    public double engagementRate() {
        return views > 0
            ? (double) (likes + shares) / views
            : 0.0;
    }

    public static class Builder {
        private String id;
        private String title;
        private int views;
        private int likes;
        private double watchTime;
        private int shares;
        private String category;
        private Double score;
        private String description;
        private String creatorId;
        private String mediaUrl;
        private String thumbnailUrl;

        public Builder id(String id) { this.id = id; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder views(int views) { this.views = views; return this; }
        public Builder likes(int likes) { this.likes = likes; return this; }
        public Builder watchTime(double watchTime) { this.watchTime = watchTime; return this; }
        public Builder shares(int shares) { this.shares = shares; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder score(Double score) { this.score = score; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder creatorId(String creatorId) { this.creatorId = creatorId; return this; }
        public Builder mediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; return this; }
        public Builder thumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; return this; }

        public Reel build() {
            return new Reel(this);
        }
    }
}
