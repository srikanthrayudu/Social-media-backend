package com.pm.mediaservice.domain.model;

import jakarta.persistence.Embeddable;

/**
 * Value Object representing interaction statistics
 */
@Embeddable
public class InteractionStats {

    private long views = 0L;
    private long likes = 0L;
    private long shares = 0L;
    private double score = 0.0;

    public InteractionStats() {
    }

    public InteractionStats(long views, long likes, long shares, double score) {
        this.views = views;
        this.likes = likes;
        this.shares = shares;
        this.score = score;
    }

    public long getViews() {
        return views;
    }

    public void setViews(long views) {
        this.views = views;
    }

    public long getLikes() {
        return likes;
    }

    public void setLikes(long likes) {
        this.likes = likes;
    }

    public long getShares() {
        return shares;
    }

    public void setShares(long shares) {
        this.shares = shares;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public void incrementViews() {
        this.views++;
    }

    public void incrementLikes() {
        this.likes++;
    }

    public void incrementShares() {
        this.shares++;
    }
}

