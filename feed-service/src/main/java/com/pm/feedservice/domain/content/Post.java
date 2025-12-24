package com.pm.feedservice.domain.content;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a social media post item shown in the user's feed.
 * Posts can be text-only, images, or mixed content.
 * score is computed by the ML ranking service (or locally as a fallback).
 */
public class Post {
    private String id;
    private String title;
    private String content;
    private String creatorId;
    private PostType postType; // TEXT_ONLY, IMAGE, IMAGES, MIXED
    private List<String> imageUrls;
    private List<String> hashtags;
    private List<String> categories;
    private long views;
    private long likes;
    private long shares;
    private String category; // Primary category for ranking
    private double score;
    private String visibility;
    private String language;
    private String location;

    public Post() {
        this.imageUrls = new ArrayList<>();
        this.hashtags = new ArrayList<>();
        this.categories = new ArrayList<>();
    }

    public Post(String id, String title, String content, String creatorId, PostType postType,
                List<String> imageUrls, List<String> hashtags, List<String> categories,
                long views, long likes, long shares, String category, double score,
                String visibility, String language, String location) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.creatorId = creatorId;
        this.postType = postType;
        this.imageUrls = imageUrls != null ? new ArrayList<>(imageUrls) : new ArrayList<>();
        this.hashtags = hashtags != null ? new ArrayList<>(hashtags) : new ArrayList<>();
        this.categories = categories != null ? new ArrayList<>(categories) : new ArrayList<>();
        this.views = views;
        this.likes = likes;
        this.shares = shares;
        this.category = category;
        this.score = score;
        this.visibility = visibility;
        this.language = language;
        this.location = location;
    }

    // Builder pattern
    public static PostBuilder builder() {
        return new PostBuilder();
    }

    public static class PostBuilder {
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

        public PostBuilder id(String id) {
            this.id = id;
            return this;
        }

        public PostBuilder title(String title) {
            this.title = title;
            return this;
        }

        public PostBuilder content(String content) {
            this.content = content;
            return this;
        }

        public PostBuilder creatorId(String creatorId) {
            this.creatorId = creatorId;
            return this;
        }

        public PostBuilder postType(PostType postType) {
            this.postType = postType;
            return this;
        }

        public PostBuilder imageUrls(List<String> imageUrls) {
            this.imageUrls = imageUrls;
            return this;
        }

        public PostBuilder hashtags(List<String> hashtags) {
            this.hashtags = hashtags;
            return this;
        }

        public PostBuilder categories(List<String> categories) {
            this.categories = categories;
            return this;
        }

        public PostBuilder views(long views) {
            this.views = views;
            return this;
        }

        public PostBuilder likes(long likes) {
            this.likes = likes;
            return this;
        }

        public PostBuilder shares(long shares) {
            this.shares = shares;
            return this;
        }

        public PostBuilder category(String category) {
            this.category = category;
            return this;
        }

        public PostBuilder score(double score) {
            this.score = score;
            return this;
        }

        public PostBuilder visibility(String visibility) {
            this.visibility = visibility;
            return this;
        }

        public PostBuilder language(String language) {
            this.language = language;
            return this;
        }

        public PostBuilder location(String location) {
            this.location = location;
            return this;
        }

        public Post build() {
            return new Post(id, title, content, creatorId, postType, imageUrls, hashtags,
                          categories, views, likes, shares, category, score, visibility,
                          language, location);
        }
    }

    // Getters and setters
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

