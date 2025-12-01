package com.pm.feedservice.application.dto;

/**
 * DTO for static reel metadata - data that doesn't change frequently.
 * Includes title, description, creator info, media URLs, etc.
 */
public class ReelStaticMetadata {

    private String id;
    private String title;
    private String description;
    private String creatorId;
    private String category;
    private long duration; // in seconds
    private String mediaUrl;
    private String thumbnailUrl;
    private String language;
    private String visibility;

    public ReelStaticMetadata() {}

    public ReelStaticMetadata(String id, String title, String description, String creatorId,
                              String category, long duration, String mediaUrl, String thumbnailUrl,
                              String language, String visibility) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.creatorId = creatorId;
        this.category = category;
        this.duration = duration;
        this.mediaUrl = mediaUrl;
        this.thumbnailUrl = thumbnailUrl;
        this.language = language;
        this.visibility = visibility;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCreatorId() { return creatorId; }
    public void setCreatorId(String creatorId) { this.creatorId = creatorId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getDuration() { return duration; }
    public void setDuration(long duration) { this.duration = duration; }

    public String getMediaUrl() { return mediaUrl; }
    public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }

    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }
}

