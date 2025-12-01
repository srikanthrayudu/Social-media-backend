package com.pm.feedservice.application.dto;

/**
 * DTO for reel interaction metadata - data that changes frequently based on user interactions.
 * Includes views, likes, shares, watch time, and engagement metrics.
 */
public class ReelInteractionMetadata {

    private String reelId;
    private long views;
    private long likes;
    private long shares;
    private long watchTime; // average watch time in seconds
    private double engagementRate;
    private double score;

    public ReelInteractionMetadata() {}

    public ReelInteractionMetadata(String reelId, long views, long likes, long shares,
                                   long watchTime, double engagementRate, double score) {
        this.reelId = reelId;
        this.views = views;
        this.likes = likes;
        this.shares = shares;
        this.watchTime = watchTime;
        this.engagementRate = engagementRate;
        this.score = score;
    }

    // Calculate engagement rate based on views
    public void calculateEngagementRate() {
        if (views > 0) {
            this.engagementRate = (double) (likes + shares) / views;
        } else {
            this.engagementRate = 0.0;
        }
    }

    // Getters and Setters
    public String getReelId() { return reelId; }
    public void setReelId(String reelId) { this.reelId = reelId; }

    public long getViews() { return views; }
    public void setViews(long views) { this.views = views; }

    public long getLikes() { return likes; }
    public void setLikes(long likes) { this.likes = likes; }

    public long getShares() { return shares; }
    public void setShares(long shares) { this.shares = shares; }

    public long getWatchTime() { return watchTime; }
    public void setWatchTime(long watchTime) { this.watchTime = watchTime; }

    public double getEngagementRate() { return engagementRate; }
    public void setEngagementRate(double engagementRate) { this.engagementRate = engagementRate; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
}

