package com.pm.mlmodelv2.presentation.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * API DTO for Reel data
 */
public class ReelDTO {
    private String id;
    private String title;
    private int views;
    private int likes;

    @JsonProperty("watchTime")
    private double watchTime;

    private int shares;
    private String category;
    private double score = 0.0;

    public ReelDTO() {
    }

    public ReelDTO(String id, String title, int views, int likes, double watchTime, int shares, String category, double score) {
        this.id = id;
        this.title = title;
        this.views = views;
        this.likes = likes;
        this.watchTime = watchTime;
        this.shares = shares;
        this.category = category;
        this.score = score;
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

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }
}

