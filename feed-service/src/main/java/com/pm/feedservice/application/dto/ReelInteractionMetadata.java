package com.pm.feedservice.application.dto;

/**
 * DTO for reel interaction metadata - data that changes frequently based on
 * user interactions.
 * Includes views, likes, shares, watch time, and engagement metrics.
 */
public record ReelInteractionMetadata(
        String reelId,
        long views,
        long likes,
        long shares,
        long watchTime,
        double engagementRate,
        double score) {
    public ReelInteractionMetadata {
        // Validation or normalization can go here
    }

    // Static factory for convenience if calculation is needed
    public static ReelInteractionMetadata create(String reelId, long views, long likes, long shares,
            long watchTime, double score) {
        double engagementRate = views > 0 ? (double) (likes + shares) / views : 0.0;
        return new ReelInteractionMetadata(reelId, views, likes, shares, watchTime, engagementRate, score);
    }

    // Getters for compatibility
    public String getReelId() {
        return reelId();
    }

    public long getViews() {
        return views();
    }

    public long getLikes() {
        return likes();
    }

    public long getShares() {
        return shares();
    }

    public long getWatchTime() {
        return watchTime();
    }

    public double getEngagementRate() {
        return engagementRate();
    }

    public double getScore() {
        return score();
    }

    // For compatibility with code calling calculateEngagementRate (though it's a
    // no-op now as it's immutable)
    public void calculateEngagementRate() {
        // No-op - engagement rate should be calculated before creation or via factory
    }
}
