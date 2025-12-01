package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.domain.feed.BoxParams;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO for a batch of reels in a specific category to be sent to ML model.
 * Supports category-wise batch ranking.
 */
public class CategoryBatchRequest {

    private String category;
    private List<ReelMetadataDto> reels;
    private BoxParams boxParams;
    private int batchNumber;
    private int totalBatches;

    public CategoryBatchRequest() {}

    public CategoryBatchRequest(String category, List<ReelMetadataDto> reels, BoxParams boxParams,
                                int batchNumber, int totalBatches) {
        this.category = category;
        this.reels = reels;
        this.boxParams = boxParams;
        this.batchNumber = batchNumber;
        this.totalBatches = totalBatches;
    }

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

    // Getters and Setters
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public List<ReelMetadataDto> getReels() { return reels; }
    public void setReels(List<ReelMetadataDto> reels) { this.reels = reels; }

    public BoxParams getBoxParams() { return boxParams; }
    public void setBoxParams(BoxParams boxParams) { this.boxParams = boxParams; }

    public int getBatchNumber() { return batchNumber; }
    public void setBatchNumber(int batchNumber) { this.batchNumber = batchNumber; }

    public int getTotalBatches() { return totalBatches; }
    public void setTotalBatches(int totalBatches) { this.totalBatches = totalBatches; }

    public int size() {
        return reels != null ? reels.size() : 0;
    }
}

