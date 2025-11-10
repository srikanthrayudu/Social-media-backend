package com.pm.feedservice.domain.content;

/**
 * Represents a short-form video (reel) item shown in the user's feed.
 * score is computed by the ML ranking service (or locally as a fallback).
 */
public class Reel {
    private String id;
    private String title;
    private String description;
    private String creatorId;
    private long views;
    private long likes;
    // watchTime is in seconds for simplicity
    private long watchTime;
    private long shares;
    // Category name like: Tech, Music, Comedy, Sports, News
    private String category;
    private double score;
    private String mediaUrl;
    private String thumbnailUrl;

    public Reel() {}

    public Reel(String id, String title, String description, String creatorId, long views, long likes,
                long watchTime, long shares, String category, double score, String mediaUrl, String thumbnailUrl) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.creatorId = creatorId;
        this.views = views;
        this.likes = likes;
        this.watchTime = watchTime;
        this.shares = shares;
        this.category = category;
        this.score = score;
        this.mediaUrl = mediaUrl;
        this.thumbnailUrl = thumbnailUrl;
    }

    // Builder pattern
    public static ReelBuilder builder() {
        return new ReelBuilder();
    }

    public static class ReelBuilder {
        private String id;
        private String title;
        private String description;
        private String creatorId;
        private long views;
        private long likes;
        private long watchTime;
        private long shares;
        private String category;
        private double score;
        private String mediaUrl;
        private String thumbnailUrl;

        public ReelBuilder id(String id) {
            this.id = id;
            return this;
        }

        public ReelBuilder title(String title) {
            this.title = title;
            return this;
        }

        public ReelBuilder description(String description) {
            this.description = description;
            return this;
        }

        public ReelBuilder creatorId(String creatorId) {
            this.creatorId = creatorId;
            return this;
        }

        public ReelBuilder views(long views) {
            this.views = views;
            return this;
        }

        public ReelBuilder likes(long likes) {
            this.likes = likes;
            return this;
        }

        public ReelBuilder watchTime(long watchTime) {
            this.watchTime = watchTime;
            return this;
        }

        public ReelBuilder shares(long shares) {
            this.shares = shares;
            return this;
        }

        public ReelBuilder category(String category) {
            this.category = category;
            return this;
        }

        public ReelBuilder score(double score) {
            this.score = score;
            return this;
        }

        public ReelBuilder mediaUrl(String mediaUrl) {
            this.mediaUrl = mediaUrl;
            return this;
        }

        public ReelBuilder thumbnailUrl(String thumbnailUrl) {
            this.thumbnailUrl = thumbnailUrl;
            return this;
        }

        public Reel build() {
            return new Reel(id, title, description, creatorId, views, likes, watchTime, shares, category, score, mediaUrl, thumbnailUrl);
        }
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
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

    public long getWatchTime() {
        return watchTime;
    }

    public void setWatchTime(long watchTime) {
        this.watchTime = watchTime;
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

    public String getMediaUrl() {
        return mediaUrl;
    }

    public void setMediaUrl(String mediaUrl) {
        this.mediaUrl = mediaUrl;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
}
