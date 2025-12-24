package com.pm.mediaservice.application.service;

import com.pm.mediaservice.application.dto.PostResponse;
import com.pm.mediaservice.infrastructure.metrics.MediaMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.StructuredTaskScope.Subtask;
import java.util.stream.Stream;

/**
 * Service for handling batch operations efficiently using Java 25 Structured
 * Concurrency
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
     * Upload multiple posts in parallel using Java 25 StructuredTaskScope
     */
    @Async
    public CompletableFuture<List<PostResponse>> batchUploadPosts(List<BatchUploadRequest> requests) {
        log.info("Starting parallel batch upload of {} posts using StructuredTaskScope.open", requests.size());

        try (var scope = StructuredTaskScope.open(Joiner.<PostResponse>allSuccessfulOrThrow())) {
            requests.forEach(request -> scope.fork(() -> processSingleUpload(request)));

            Stream<Subtask<PostResponse>> subtasks = scope.join();

            List<PostResponse> results = subtasks
                    .map(Subtask::get)
                    .filter(java.util.Objects::nonNull)
                    .toList();

            log.info("Batch upload completed: {} successful", results.size());
            return CompletableFuture.completedFuture(results);
        } catch (Exception e) {
            log.error("Batch upload failed fundamentally", e);
            throw new RuntimeException("Batch upload failed", e);
        }
    }

    private PostResponse processSingleUpload(BatchUploadRequest request) {
        try {
            var sample = metrics.startUploadTimer();

            PostResponse response;
            if (request.images() != null && !request.images().isEmpty()) {
                response = postService.createImagePost(request.images(), request.command());
            } else {
                response = postService.createTextPost(request.command());
            }

            metrics.incrementPostUpload();
            metrics.recordUploadDuration(sample);
            return response;

        } catch (Exception e) {
            log.error("Failed to upload post in batch: {}", request.command().title(), e);
            metrics.incrementUploadFailure();
            return null;
        }
    }

    /**
     * Delete multiple items in parallel using Java 25 StructuredTaskScope
     */
    @Async
    public CompletableFuture<Void> batchDeletePosts(List<Long> postIds) {
        log.info("Starting parallel batch delete of {} posts", postIds.size());

        try (var scope = StructuredTaskScope.open(Joiner.<Void>awaitAllSuccessfulOrThrow())) {
            postIds.forEach(postId -> scope.fork(() -> {
                postService.deletePost(postId);
                return null;
            }));

            scope.join();
            log.info("Batch delete completed for {} posts", postIds.size());
            return CompletableFuture.completedFuture(null);
        } catch (Exception e) {
            log.error("Batch delete failed", e);
            throw new RuntimeException("Batch delete failed", e);
        }
    }

    // DTO for batch upload request
    public record BatchUploadRequest(
            com.pm.mediaservice.application.dto.CreatePostCommand command,
            List<MultipartFile> images) {
    }
}
