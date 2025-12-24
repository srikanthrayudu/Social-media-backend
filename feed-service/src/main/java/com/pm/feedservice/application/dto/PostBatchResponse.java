package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.content.Post;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Response from ML model after ranking posts.
 */
public class PostBatchResponse {
    private String category;
    private List<PostMetadataDto> rankedPosts;
    private int batchNumber;
    private int totalBatches;

    public PostBatchResponse() {
    }

    public PostBatchResponse(String category, List<PostMetadataDto> rankedPosts,
                            int batchNumber, int totalBatches) {
        this.category = category;
        this.rankedPosts = rankedPosts;
        this.batchNumber = batchNumber;
        this.totalBatches = totalBatches;
    }

    public List<Post> toPosts() {
        if (rankedPosts == null) return List.of();
        return rankedPosts.stream()
            .map(PostMetadataDto::toPost)
            .collect(Collectors.toList());
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<PostMetadataDto> getRankedPosts() {
        return rankedPosts;
    }

    public void setRankedPosts(List<PostMetadataDto> rankedPosts) {
        this.rankedPosts = rankedPosts;
    }

    public int getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(int batchNumber) {
        this.batchNumber = batchNumber;
    }

    public int getTotalBatches() {
        return totalBatches;
    }

    public void setTotalBatches(int totalBatches) {
        this.totalBatches = totalBatches;
    }
}

