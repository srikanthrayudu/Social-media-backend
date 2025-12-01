package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.content.Reel;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO for ML model response containing ranked reels for a category batch.
 */
public class CategoryBatchResponse {

    private String category;
    private List<RankedReelDto> rankedReels;
    private int batchNumber;
    private int totalBatches;

    public CategoryBatchResponse() {}

    public CategoryBatchResponse(String category, List<RankedReelDto> rankedReels,
                                  int batchNumber, int totalBatches) {
        this.category = category;
        this.rankedReels = rankedReels;
        this.batchNumber = batchNumber;
        this.totalBatches = totalBatches;
    }

    /**
     * Convert ranked reels to domain Reel objects
     */
    public List<Reel> toReels() {
        if (rankedReels == null) return List.of();
        return rankedReels.stream()
            .map(RankedReelDto::toReel)
            .collect(Collectors.toList());
    }

    // Getters and Setters
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public List<RankedReelDto> getRankedReels() { return rankedReels; }
    public void setRankedReels(List<RankedReelDto> rankedReels) { this.rankedReels = rankedReels; }

    public int getBatchNumber() { return batchNumber; }
    public void setBatchNumber(int batchNumber) { this.batchNumber = batchNumber; }

    public int getTotalBatches() { return totalBatches; }
    public void setTotalBatches(int totalBatches) { this.totalBatches = totalBatches; }

    /**
     * DTO for a ranked reel returned from ML model
     */
    public static class RankedReelDto {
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

        public RankedReelDto() {}

        public Reel toReel() {
            return Reel.builder()
                .id(id)
                .title(title)
                .description(description)
                .creatorId(creatorId)
                .views(views)
                .likes(likes)
                .watchTime(watchTime)
                .shares(shares)
                .category(category)
                .score(score)
                .mediaUrl(mediaUrl)
                .thumbnailUrl(thumbnailUrl)
                .build();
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

        public long getViews() { return views; }
        public void setViews(long views) { this.views = views; }

        public long getLikes() { return likes; }
        public void setLikes(long likes) { this.likes = likes; }

        public long getWatchTime() { return watchTime; }
        public void setWatchTime(long watchTime) { this.watchTime = watchTime; }

        public long getShares() { return shares; }
        public void setShares(long shares) { this.shares = shares; }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }

        public double getScore() { return score; }
        public void setScore(double score) { this.score = score; }

        public String getMediaUrl() { return mediaUrl; }
        public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }

        public String getThumbnailUrl() { return thumbnailUrl; }
        public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }
    }
}

