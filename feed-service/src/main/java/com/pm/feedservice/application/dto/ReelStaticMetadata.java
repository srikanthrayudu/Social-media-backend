package com.pm.feedservice.application.dto;

/**
 * DTO for static reel metadata - data that doesn't change frequently.
 * Includes title, description, creator info, media URLs, etc.
 */
public record ReelStaticMetadata(
        String id,
        String title,
        String description,
        String creatorId,
        String category,
        long duration,
        String mediaUrl,
        String thumbnailUrl,
        String language,
        String visibility) {
    // Getters for compatibility
    public String getId() {
        return id();
    }

    public String getTitle() {
        return title();
    }

    public String getDescription() {
        return description();
    }

    public String getCreatorId() {
        return creatorId();
    }

    public String getCategory() {
        return category();
    }

    public long getDuration() {
        return duration();
    }

    public String getMediaUrl() {
        return mediaUrl();
    }

    public String getThumbnailUrl() {
        return thumbnailUrl();
    }

    public String getLanguage() {
        return language();
    }

    public String getVisibility() {
        return visibility();
    }
}
