package com.pm.mediaservice.application.dto;

import java.io.Serializable;

/**
 * Message payload for video processing queue
 */
public class VideoProcessingMessage implements Serializable {

    private String reelId;
    private String videoUrl;
    private String creatorId;
    private Long duration;
    private String category;

    public VideoProcessingMessage() {
    }

    public VideoProcessingMessage(String reelId, String videoUrl, String creatorId, Long duration, String category) {
        this.reelId = reelId;
        this.videoUrl = videoUrl;
        this.creatorId = creatorId;
        this.duration = duration;
        this.category = category;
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

    @Override
    public String toString() {
        return "VideoProcessingMessage{" +
                "reelId='" + reelId + '\'' +
                ", videoUrl='" + videoUrl + '\'' +
                ", creatorId='" + creatorId + '\'' +
                ", duration=" + duration +
                ", category='" + category + '\'' +
                '}';
    }
}

