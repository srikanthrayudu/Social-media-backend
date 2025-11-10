package com.pm.mlmodelv2.domain.entities;

import java.util.HashMap;
import java.util.Map;

/**
 * Domain Entity: Reel
 * Represents a reel in the feed ranking domain.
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

    /**
     * Validate domain invariants
     */
    public Reel(String id, String title, int views, int likes, double watchTime, int shares, String category) {
        if (views < 0) {
            throw new IllegalArgumentException("Views cannot be negative");
        }
        if (likes < 0) {
            throw new IllegalArgumentException("Likes cannot be negative");
        }
        if (watchTime < 0) {
            throw new IllegalArgumentException("Watch time cannot be negative");
        }
        if (shares < 0) {
            throw new IllegalArgumentException("Shares cannot be negative");
        }

        this.id = id;
        this.title = title;
        this.views = views;
        this.likes = likes;
        this.watchTime = watchTime;
        this.shares = shares;
        this.category = category;
        this.score = null;
    }

    /**
     * Business rule: Assign ranking score to the reel
     */
    public void assignScore(double score) {
        this.score = score;
    }

    /**
     * Return key engagement metrics as a map
     */
    public Map<String, Double> getEngagementMetrics() {
        Map<String, Double> metrics = new HashMap<>();
        metrics.put("views", (double) views);
        metrics.put("likes", (double) likes);
        metrics.put("watchTime", watchTime);
        metrics.put("shares", (double) shares);
        return metrics;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getViews() {
        return views;
    }

    public void setViews(int views) {
        this.views = views;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public double getWatchTime() {
        return watchTime;
    }

    public void setWatchTime(double watchTime) {
        this.watchTime = watchTime;
    }

    public int getShares() {
        return shares;
    }

    public void setShares(int shares) {
        this.shares = shares;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }
}

