package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.content.MediaType;

/**
 * DTO for unified feed items that can represent either a Reel or a Post.
 * Used in combined home feed responses.
 */
public class FeedItemDto {
    private String id;
    private MediaType type;  // REEL or POST
    private String title;
    private String creatorId;
    private String category;
    private double score;
    private long views;
    private long likes;
    private long shares;

    // Content - either reel or post
    private ReelDto reel;
    private PostDto post;

    public FeedItemDto() {
    }

    public FeedItemDto(String id, MediaType type, String title, String creatorId, String category,
                       double score, long views, long likes, long shares, ReelDto reel, PostDto post) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.creatorId = creatorId;
        this.category = category;
        this.score = score;
        this.views = views;
        this.likes = likes;
        this.shares = shares;
        this.reel = reel;
        this.post = post;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public MediaType getType() {
        return type;
    }

    public void setType(MediaType type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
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

    public ReelDto getReel() {
        return reel;
    }

    public void setReel(ReelDto reel) {
        this.reel = reel;
    }

    public PostDto getPost() {
        return post;
    }

    public void setPost(PostDto post) {
        this.post = post;
    }
}

