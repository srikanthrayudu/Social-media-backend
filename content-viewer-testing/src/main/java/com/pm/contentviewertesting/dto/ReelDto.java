package com.pm.contentviewertesting.dto;

/**
 * DTO for reel data from the feed service.
 * Contains all fields needed for dashboard display and analysis.
 */
public class ReelDto {
    public String id;
    public String title;
    public String description;
    public String creatorId;
    public long views;
    public long likes;
    public long watchTime;
    public long shares;
    public String category;
    public double score;
    public String mediaUrl;
    public String thumbnailUrl;

    @Override
    public String toString() {
        return "ReelDto{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", score=" + score +
                ", views=" + views +
                ", likes=" + likes +
                '}';
    }
}

