package com.pm.mediaservice.domain.model;

import jakarta.persistence.Embeddable;

/**
 * Value Object representing media URLs
 */
@Embeddable
public class MediaUrls {

    private String mediaUrl;
    private String thumbnailUrl;

    public MediaUrls() {
    }

    public MediaUrls(String mediaUrl, String thumbnailUrl) {
        this.mediaUrl = mediaUrl;
        this.thumbnailUrl = thumbnailUrl;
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

