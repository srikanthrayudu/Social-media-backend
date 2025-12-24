package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.domain.feed.BoxParams;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO for a batch of reels in a specific category to be sent to ML model.
 * Supports category-wise batch ranking.
 */
public record CategoryBatchRequest(
        String category,
        List<ReelMetadataDto> reels,
        BoxParams boxParams,
        int batchNumber,
        int totalBatches) {
    /**
     * Factory method to create from domain Reels
     */
    public static CategoryBatchRequest fromReels(String category, List<Reel> reels, BoxParams boxParams,
            int batchNumber, int totalBatches) {
        List<ReelMetadataDto> metadataList = reels.stream()
                .map(ReelMetadataDto::fromReel)
                .collect(Collectors.toList());

        return new CategoryBatchRequest(category, metadataList, boxParams, batchNumber, totalBatches);
    }

    public int size() {
        return reels != null ? reels.size() : 0;
    }

    // Getters for compatibility
    public String getCategory() {
        return category();
    }

    public List<ReelMetadataDto> getReels() {
        return reels();
    }

    public BoxParams getBoxParams() {
        return boxParams();
    }

    public int getBatchNumber() {
        return batchNumber();
    }

    public int getTotalBatches() {
        return totalBatches();
    }
}
