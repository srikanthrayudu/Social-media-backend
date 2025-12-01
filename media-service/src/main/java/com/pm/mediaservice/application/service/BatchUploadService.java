package com.pm.mediaservice.application.service;

import com.pm.mediaservice.application.dto.PostResponse;
import com.pm.mediaservice.application.dto.ReelResponse;
import com.pm.mediaservice.infrastructure.metrics.MediaMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Service for handling batch operations efficiently
 */
@Service
public class BatchUploadService {

    private static final Logger log = LoggerFactory.getLogger(BatchUploadService.class);

    private final PostApplicationService postService;
    private final MediaMetrics metrics;

    public BatchUploadService(PostApplicationService postService, MediaMetrics metrics) {
        this.postService = postService;
        this.metrics = metrics;
    }

    /**
     * Upload multiple posts asynchronously
     */
    @Async
    public CompletableFuture<List<PostResponse>> batchUploadPosts(
            List<BatchUploadRequest> requests) {

        log.info("Starting batch upload of {} posts", requests.size());
        List<PostResponse> results = new ArrayList<>();

        for (BatchUploadRequest request : requests) {
            try {
                var sample = metrics.startUploadTimer();

                // Process each upload
                PostResponse response;
                if (request.images() != null && !request.images().isEmpty()) {
                    response = postService.createImagePost(request.images(), request.command());
                } else {
                    response = postService.createTextPost(request.command());
                }

                results.add(response);
                metrics.incrementPostUpload();
                metrics.recordUploadDuration(sample);

            } catch (Exception e) {
                log.error("Failed to upload post in batch: {}", request.command().title(), e);
                metrics.incrementUploadFailure();
            }
        }

        log.info("Batch upload completed: {}/{} successful",
            results.size(), requests.size());

        return CompletableFuture.completedFuture(results);
    }

    /**
     * Delete multiple items asynchronously
     */
    @Async
    public CompletableFuture<Void> batchDeletePosts(List<Long> postIds) {
        log.info("Starting batch delete of {} posts", postIds.size());

        int deleted = 0;
        for (Long postId : postIds) {
            try {
                postService.deletePost(postId);
                deleted++;
            } catch (Exception e) {
                log.error("Failed to delete post {} in batch", postId, e);
            }
        }

        log.info("Batch delete completed: {}/{} successful", deleted, postIds.size());
        return CompletableFuture.completedFuture(null);
    }

    // DTO for batch upload request
    public record BatchUploadRequest(
        com.pm.mediaservice.application.dto.CreatePostCommand command,
        List<MultipartFile> images
    ) {}
}

