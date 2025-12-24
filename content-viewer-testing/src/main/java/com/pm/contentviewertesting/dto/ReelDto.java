package com.pm.contentviewertesting.dto;

/**
 * DTO for reel data from the feed service.
 * Contains all fields needed for dashboard display and analysis.
 */
public record ReelDto(
        String id,
        String title,
        String description,
        String creatorId,
        long views,
        long likes,
        long watchTime,
        long shares,
        String category,
        double score,
        String mediaUrl,
        String thumbnailUrl
) {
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
