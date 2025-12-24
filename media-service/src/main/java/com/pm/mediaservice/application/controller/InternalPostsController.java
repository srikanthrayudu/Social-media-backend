package com.pm.mediaservice.application.controller;

import com.pm.mediaservice.application.dto.PostResponse;
import com.pm.mediaservice.application.service.PostApplicationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Internal API Controller for Posts - service-to-service communication.
 * These endpoints bypass JWT authentication and are meant for internal microservices like Feed Service.
 */
@RestController
@RequestMapping("/internal/posts")
public class InternalPostsController {
    private static final Logger log = LoggerFactory.getLogger(InternalPostsController.class);

    private final PostApplicationService postApplicationService;
    private final PostCategoryService postCategoryService;

    public InternalPostsController(PostApplicationService postApplicationService,
                                   PostCategoryService postCategoryService) {
        this.postApplicationService = postApplicationService;
        this.postCategoryService = postCategoryService;
    }

    /**
     * Fetch posts by category for Feed Service.
     * No authentication required - internal service-to-service call.
     *
     * @param category Category to filter by
     * @param page Page number (0-based)
     * @param size Number of posts per page
     * @return List of posts
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<PostResponse>> getPostsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {

        log.info("Internal API: Fetching posts for category={}, page={}, size={}", category, page, size);

        List<PostResponse> posts = postCategoryService.getPostsByCategory(category, page, size);

        log.info("Internal API: Returning {} posts for category {}", posts.size(), category);
        return ResponseEntity.ok(posts);
    }

    /**
     * Fetch all public posts with pagination.
     * No authentication required - internal service-to-service call.
     *
     * @param page Page number (0-based)
     * @param size Number of posts per page
     * @return List of posts
     */
    @GetMapping
    public ResponseEntity<List<PostResponse>> getAllPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {

        log.info("Internal API: Fetching all posts, page={}, size={}", page, size);

        List<PostResponse> posts = postApplicationService.getPostsFeed(page, size);

        log.info("Internal API: Returning {} posts", posts.size());
        return ResponseEntity.ok(posts);
    }

    /**
     * Get a specific post by ID.
     * No authentication required - internal service-to-service call.
     *
     * @param id Post ID
     * @return Post details
     */
    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPostById(@PathVariable Long id) {
        log.info("Internal API: Fetching post with id={}", id);

        PostResponse post = postApplicationService.getPostById(id);
        if (post == null) {
            log.warn("Internal API: Post not found with id={}", id);
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(post);
    }
}

