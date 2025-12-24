package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.content.Reel;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO for ML model response containing ranked reels for a category batch.
 */
public record CategoryBatchResponse(
        String category,
        List<RankedReelDto> rankedReels,
        int batchNumber,
        int totalBatches) {
    /**
     * Convert ranked reels to domain Reel objects
     */
    public List<Reel> toReels() {
        if (rankedReels == null)
            return List.of();
        return rankedReels.stream()
                .map(RankedReelDto::toReel)
                .collect(Collectors.toList());
    }

    // Getters for compatibility
    public String getCategory() {
        return category();
    }

    public List<RankedReelDto> getRankedReels() {
        return rankedReels();
    }

    public int getBatchNumber() {
        return batchNumber();
    }

    public int getTotalBatches() {
        return totalBatches();
    }

    /**
     * DTO for a ranked reel returned from ML model
     */
    public record RankedReelDto(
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
            String thumbnailUrl) {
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

        public long getViews() {
            return views();
        }

        public long getLikes() {
            return likes();
        }

        public long getWatchTime() {
            return watchTime();
        }

        public long getShares() {
            return shares();
        }

        public String getCategory() {
            return category();
        }

        public double getScore() {
            return score();
        }

        public String getMediaUrl() {
            return mediaUrl();
        }

        public String getThumbnailUrl() {
            return thumbnailUrl();
        }
    }
}
