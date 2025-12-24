package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.content.PostType;

import java.util.List;

/**
 * DTO for Post responses from Feed Service.
 * Used in combined feed responses.
 */
public class PostDto {
    private String id;
    private String title;
    private String content;
    private String creatorId;
    private PostType postType;
    private List<String> imageUrls;
    private List<String> hashtags;
    private List<String> categories;
    private long views;
    private long likes;
    private long shares;
    private String category;
    private double score;
    private String visibility;
    private String language;
    private String location;

    public PostDto() {
    }

    public PostDto(String id, String title, String content, String creatorId, PostType postType,
                   List<String> imageUrls, List<String> hashtags, List<String> categories,
                   long views, long likes, long shares, String category, double score,
                   String visibility, String language, String location) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.creatorId = creatorId;
        this.postType = postType;
        this.imageUrls = imageUrls;
        this.hashtags = hashtags;
        this.categories = categories;
        this.views = views;
        this.likes = likes;
        this.shares = shares;
        this.category = category;
        this.score = score;
        this.visibility = visibility;
        this.language = language;
        this.location = location;
    }

    // Getters and Setters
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }

    public PostType getPostType() {
        return postType;
    }

    public void setPostType(PostType postType) {
        this.postType = postType;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public List<String> getHashtags() {
        return hashtags;
    }

    public void setHashtags(List<String> hashtags) {
        this.hashtags = hashtags;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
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

    public String getVisibility() {
        return visibility;
    }

    public void setVisibility(String visibility) {
        this.visibility = visibility;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}

