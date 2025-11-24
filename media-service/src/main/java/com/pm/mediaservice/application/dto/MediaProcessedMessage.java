package com.pm.mediaservice.application.dto;

import java.io.Serializable;

/**
 * Message payload for media processed event
 * Sent to ml-model and feed-service when media is ready
 */
public class MediaProcessedMessage implements Serializable {

    private String reelId;
    private String videoUrl;
    private String thumbnailUrl;
    private String creatorId;
    private Long duration;
    private String category;
    private String status; // SUCCESS, FAILED
    private String errorMessage;

    public MediaProcessedMessage() {
    }

    public MediaProcessedMessage(String reelId, String videoUrl, String thumbnailUrl,
                                 String creatorId, Long duration, String category, String status) {
        this.reelId = reelId;
        this.videoUrl = videoUrl;
        this.thumbnailUrl = thumbnailUrl;
        this.creatorId = creatorId;
        this.duration = duration;
        this.category = category;
        this.status = status;
    }

    // Getters and Setters
    public String getReelId() {
        return reelId;
    }

    public void setReelId(String reelId) {
        this.reelId = reelId;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }

    public Long getDuration() {
        return duration;
    }

    public void setDuration(Long duration) {
        this.duration = duration;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return "MediaProcessedMessage{" +
                "reelId='" + reelId + '\'' +
                ", videoUrl='" + videoUrl + '\'' +
                ", thumbnailUrl='" + thumbnailUrl + '\'' +
                ", creatorId='" + creatorId + '\'' +
                ", duration=" + duration +
                ", category='" + category + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}

