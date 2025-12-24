package com.pm.feedservice.application.dto;

import com.pm.feedservice.domain.content.Post;
import com.pm.feedservice.domain.feed.BoxParams;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Batch request for posts to be ranked by ML model.
 */
public class PostBatchRequest {
    private String category;
    private List<PostMetadataDto> posts;
    private BoxParams boxParams;
    private int batchNumber;
    private int totalBatches;

    public PostBatchRequest() {
    }

    public PostBatchRequest(String category, List<PostMetadataDto> posts, BoxParams boxParams,
                           int batchNumber, int totalBatches) {
        this.category = category;
        this.posts = posts;
        this.boxParams = boxParams;
        this.batchNumber = batchNumber;
        this.totalBatches = totalBatches;
    }

    public static PostBatchRequest fromPosts(String category, List<Post> posts, BoxParams boxParams,
                                            int batchNumber, int totalBatches) {
        List<PostMetadataDto> postDtos = posts.stream()
            .map(PostMetadataDto::fromPost)
            .collect(Collectors.toList());
        return new PostBatchRequest(category, postDtos, boxParams, batchNumber, totalBatches);
    }

    public int size() {
        return posts != null ? posts.size() : 0;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<PostMetadataDto> getPosts() {
        return posts;
    }

    public void setPosts(List<PostMetadataDto> posts) {
        this.posts = posts;
    }

    public BoxParams getBoxParams() {
        return boxParams;
    }

    public void setBoxParams(BoxParams boxParams) {
        this.boxParams = boxParams;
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

