package com.pm.mediaservice.presentation;

import com.pm.mediaservice.application.dto.CreatePostCommand;
import com.pm.mediaservice.application.dto.PostResponse;
import com.pm.mediaservice.application.service.PostApplicationService;
import com.pm.mediaservice.infrastructure.external.UserServiceClient;
import com.pm.mediaservice.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/media/posts")
@Validated
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"},
             allowedHeaders = "*",
             methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
@Tag(name = "Posts", description = "Create and manage social media posts")
public class PostController {

    private static final Logger log = LoggerFactory.getLogger(PostController.class);

    private final PostApplicationService postService;
    private final UserServiceClient userServiceClient;

    public PostController(PostApplicationService postService,
                         UserServiceClient userServiceClient) {
        this.postService = postService;
        this.userServiceClient = userServiceClient;
    }

    /**
     * Create a text-only post
     */
    @Operation(summary = "Create text post", description = "Create a post with text only")
    @PostMapping(value = "/text", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> createTextPost(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestBody CreatePostRequest request
    ) {
        // Security: Get creator ID from JWT
        if (authenticatedUser == null) {
            log.warn("❌ Unauthenticated post creation attempt");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "Authentication required",
                            "message", "You must be logged in to create posts"
                    ));
        }

        String creatorId = authenticatedUser.getUserId();
        log.info("Creating text post for authenticated creator: {}, title: {}", creatorId, request.title());

        // Validate creator exists
        if (!userServiceClient.userExists(creatorId)) {
            log.warn("❌ Creator not found: {}", creatorId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "error", "Invalid creator",
                            "message", "Creator does not exist or is inactive"
                    ));
        }

        CreatePostCommand command = new CreatePostCommand(
            creatorId,
            request.title(),
            request.content(),
            request.hashtags(),
            request.tags(),
            request.categories(),
            request.language(),
            request.visibility(),
            request.location()
        );

        PostResponse created = postService.createTextPost(command);
        return ResponseEntity.created(URI.create("/media/posts/" + created.id())).body(created);
    }

    /**
     * Create a post with images
     */
    @Operation(summary = "Create image post", description = "Create a post with one or more images")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createImagePost(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestPart(value = "images", required = true) List<MultipartFile> images,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "hashtags", required = false) List<String> hashtags,
            @RequestParam(value = "tags", required = false) List<String> tags,
            @RequestParam(value = "categories", required = false) List<String> categories,
            @RequestParam(value = "language", required = false) String language,
            @RequestParam(value = "visibility", required = false, defaultValue = "PUBLIC") String visibility,
            @RequestParam(value = "location", required = false) String location
    ) {
        // Security: Get creator ID from JWT
        if (authenticatedUser == null) {
            log.warn("❌ Unauthenticated post creation attempt");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "Authentication required",
                            "message", "You must be logged in to create posts"
                    ));
        }

        String creatorId = authenticatedUser.getUserId();
        log.info("Creating image post for authenticated creator: {}, images: {}", creatorId, images.size());

        // Validate creator exists
        if (!userServiceClient.userExists(creatorId)) {
            log.warn("❌ Creator not found: {}", creatorId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "error", "Invalid creator",
                            "message", "Creator does not exist or is inactive"
                    ));
        }

        CreatePostCommand command = new CreatePostCommand(
            creatorId,
            title,
            content,
            hashtags,
            tags,
            categories,
            language,
            visibility,
            location
        );

        PostResponse created = postService.createImagePost(images, command);
        return ResponseEntity.created(URI.create("/media/posts/" + created.id())).body(created);
    }

    /**
     * Get post by ID
     */
    @Operation(summary = "Get post by ID")
    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPost(@PathVariable Long id) {
        PostResponse post = postService.getPostById(id);
        return ResponseEntity.ok(post);
    }

    /**
     * Get all posts (feed)
     */
    @Operation(summary = "Get posts feed", description = "Get paginated list of public posts")
    @GetMapping("/feed")
    public ResponseEntity<List<PostResponse>> getFeed(
            @RequestParam(value = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(value = "size", defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        List<PostResponse> posts = postService.getPostsFeed(page, size);
        return ResponseEntity.ok(posts);
    }

    /**
     * Get posts by creator
     */
    @Operation(summary = "Get posts by creator")
    @GetMapping("/creator/{creatorId}")
    public ResponseEntity<List<PostResponse>> getPostsByCreator(
            @PathVariable String creatorId,
            @RequestParam(value = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(value = "size", defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        List<PostResponse> posts = postService.getPostsByCreator(creatorId, page, size);
        return ResponseEntity.ok(posts);
    }

    /**
     * Record interaction
     */
    @Operation(summary = "Record interaction", description = "Record VIEW, LIKE, or SHARE")
    @PostMapping("/{id}/interaction")
    public ResponseEntity<Void> recordInteraction(
            @PathVariable Long id,
            @RequestParam("type") String type
    ) {
        postService.recordInteraction(id, type);
        return ResponseEntity.accepted().build();
    }

    /**
     * Update post content
     */
    @Operation(summary = "Update post content")
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePost(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        if (authenticatedUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Authentication required"));
        }

        String newContent = body.get("content");
        if (newContent == null || newContent.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Content is required"));
        }

        PostResponse updated = postService.updatePost(id, newContent);
        return ResponseEntity.ok(updated);
    }

    /**
     * Delete post
     */
    @Operation(summary = "Delete post")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePost(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @PathVariable Long id
    ) {
        if (authenticatedUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Authentication required"));
        }

        postService.deletePost(id);
        return ResponseEntity.noContent().build();
    }

    // Request DTO
    record CreatePostRequest(
        String title,
        String content,
        List<String> hashtags,
        List<String> tags,
        List<String> categories,
        String language,
        String visibility,
        String location
    ) {}
}

