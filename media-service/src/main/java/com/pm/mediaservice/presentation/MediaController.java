package com.pm.mediaservice.presentation;

import com.pm.mediaservice.application.dto.ChunkedUploadSession;
import com.pm.mediaservice.application.dto.RecordInteractionCommand;
import com.pm.mediaservice.application.dto.ReelResponse;
import com.pm.mediaservice.application.dto.UploadReelCommand;
import com.pm.mediaservice.application.service.ChunkedUploadService;
import com.pm.mediaservice.application.service.ReelApplicationService;
import com.pm.mediaservice.infrastructure.external.UserQuotaDTO;
import com.pm.mediaservice.infrastructure.external.UserServiceClient;
import com.pm.mediaservice.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/media/reels")
@Validated
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"},
             allowedHeaders = "*",
             methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
@Tag(name = "Reels", description = "Upload and retrieve reels")
public class MediaController {

    private static final Logger log = LoggerFactory.getLogger(MediaController.class);

    private final ReelApplicationService applicationService;
    private final ChunkedUploadService chunkedUploadService;
    private final UserServiceClient userServiceClient;

    public MediaController(ReelApplicationService applicationService,
                          ChunkedUploadService chunkedUploadService,
                          UserServiceClient userServiceClient) {
        this.applicationService = applicationService;
        this.chunkedUploadService = chunkedUploadService;
        this.userServiceClient = userServiceClient;
    }

    /**
     * Upload a new reel. Accepts multipart/form-data with the video file and metadata fields.
     * The creator ID is automatically extracted from the JWT token.
     */
    @Operation(summary = "Upload a reel", description = "Uploads a video and generates a thumbnail")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @Parameter(description = "Video file to upload") @RequestPart("file") MultipartFile file,
            @RequestParam("title") @NotBlank String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "hashtags", required = false) List<String> hashtags,
            @RequestParam(value = "tags", required = false) List<String> tags,
            @RequestParam(value = "categoryBoxes", required = false) List<String> categoryBoxes,
            @RequestParam(value = "language", required = false) String language,
            @RequestParam(value = "visibility", required = false, defaultValue = "PUBLIC") String visibility,
            @RequestParam(value = "location", required = false) String location
    ) {
        // Security: Get creator ID from authenticated user (JWT token)
        if (authenticatedUser == null) {
            log.warn("❌ Unauthenticated upload attempt");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "Authentication required",
                            "message", "You must be logged in to upload content"
                    ));
        }

        String creatorId = authenticatedUser.getUserId();
        log.info("Upload request for authenticated creator: {}, title: {}", creatorId, title);

        // ✅ Validate creator exists (should always pass since user is authenticated)
        if (!userServiceClient.userExists(creatorId)) {
            log.warn("❌ Authenticated creator not found in user service: {}", creatorId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "error", "Invalid creator",
                            "message", "Creator does not exist or is inactive",
                            "creatorId", creatorId
                    ));
        }

        // ✅ Check quota
        UserQuotaDTO quota = userServiceClient.getUserQuota(creatorId);
        if (!quota.canUpload(file.getSize())) {
            log.warn("❌ Upload quota exceeded for creator: {}. {}", creatorId, quota.getRemainingQuotaInfo());
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                    .body(Map.of(
                            "error", "Quota exceeded",
                            "message", "Upload quota limit reached",
                            "quota", quota.getRemainingQuotaInfo(),
                            "requestedSize", file.getSize(),
                            "maxVideoSize", quota.getMaxVideoSizeBytes()
                    ));
        }

        UploadReelCommand command = new UploadReelCommand(
                creatorId, title, description, hashtags, tags, categoryBoxes,
                language, visibility, location
        );
        ReelResponse created = applicationService.uploadReel(file, command);
        return ResponseEntity.created(URI.create("/media/reels/" + created.id())).body(created);
    }

    /**
     * Create reel with metadata only - reuse existing video URLs from MinIO.
     * This saves storage by allowing multiple reels to reference the same video file.
     * The creator ID is automatically extracted from the JWT token.
     */
    @Operation(summary = "Create reel (metadata only)",
               description = "Creates a reel using existing video URLs from MinIO - no file upload needed")
    @PostMapping(value = "/metadata", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<?> uploadMetadataOnly(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestParam("title") @NotBlank String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "hashtags", required = false) List<String> hashtags,
            @RequestParam(value = "tags", required = false) List<String> tags,
            @RequestParam(value = "categoryBoxes", required = false) List<String> categoryBoxes,
            @RequestParam(value = "language", required = false) String language,
            @RequestParam(value = "visibility", required = false, defaultValue = "PUBLIC") String visibility,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam("mediaUrl") @NotBlank String mediaUrl,
            @RequestParam(value = "thumbnailUrl", required = false) String thumbnailUrl,
            @RequestParam(value = "duration", required = false) Long duration
    ) {
        // Security: Get creator ID from authenticated user (JWT token)
        if (authenticatedUser == null) {
            log.warn("❌ Unauthenticated metadata-only upload attempt");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "Authentication required",
                            "message", "You must be logged in to create content"
                    ));
        }

        String creatorId = authenticatedUser.getUserId();
        log.info("✨ Metadata-only upload for authenticated creator: {}, title: {}, mediaUrl: {}", creatorId, title, mediaUrl);

        // ✅ Validate creator exists
        if (!userServiceClient.userExists(creatorId)) {
            log.warn("❌ Authenticated creator not found in user service: {}", creatorId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "error", "Invalid creator",
                            "message", "Creator does not exist or is inactive",
                            "creatorId", creatorId
                    ));
        }

        UploadReelCommand command = new UploadReelCommand(
                creatorId, title, description, hashtags, tags, categoryBoxes,
                language, visibility, location
        );

        ReelResponse created = applicationService.createReelMetadataOnly(
                command, mediaUrl, thumbnailUrl, duration != null ? duration : 60L
        );

        return ResponseEntity.created(URI.create("/media/reels/" + created.id())).body(created);
    }

    @Operation(summary = "Get reel by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ReelResponse> get(@PathVariable("id") Long id) {
        return ResponseEntity.ok(applicationService.getReelById(id));
    }

    @Operation(summary = "List reels", description = "Optionally filter by category/creator and paginate")
    @GetMapping
    public ResponseEntity<List<ReelResponse>> list(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "creatorId", required = false) String creatorId,
            @RequestParam(value = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(value = "size", defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        List<ReelResponse> data;
        if (creatorId != null && !creatorId.isBlank()) {
            data = applicationService.listReelsByCreator(creatorId, page, size);
        } else if (category != null && !category.isBlank()) {
            data = applicationService.listReelsByCategory(category, page, size);
        } else {
            data = applicationService.listReels(page, size);
        }
        return ResponseEntity.ok(data);
    }

    @Operation(summary = "Record an interaction", description = "Increment counters: VIEW, LIKE, or SHARE")
    @PostMapping("/{id}/interaction")
    public ResponseEntity<Void> interaction(
            @PathVariable("id") Long id,
            @RequestParam("type") @NotBlank String type
    ) {
        RecordInteractionCommand.InteractionType interactionType =
                RecordInteractionCommand.InteractionType.valueOf(type.toUpperCase());
        RecordInteractionCommand command = new RecordInteractionCommand(id, interactionType);
        applicationService.recordInteraction(command);
        return ResponseEntity.accepted().build();
    }

    @Operation(summary = "Auto-generate demo media", description = "Creates N demo entries with simulated CDN URLs")
    @PostMapping("/autogen")
    public ResponseEntity<List<ReelResponse>> autogen(@RequestParam(name = "count", defaultValue = "20") @Min(1) @Max(1000) int count) {
        return ResponseEntity.ok(applicationService.autoGenerateReels(count));
    }

    // ========== CHUNKED UPLOAD ENDPOINTS ==========

    @Operation(summary = "Initialize chunked upload",
               description = "Start a chunked upload session for large video files")
    @PostMapping("/upload/init")
    public ResponseEntity<Map<String, Object>> initChunkedUpload(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestParam("fileName") @NotBlank String fileName,
            @RequestParam("totalSize") long totalSize,
            @RequestParam("totalChunks") int totalChunks
    ) {
        // Security: Get creator ID from authenticated user
        if (authenticatedUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Authentication required");
            error.put("message", "You must be logged in to upload content");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        String creatorId = authenticatedUser.getUserId();
        String uploadId = chunkedUploadService.initializeUpload(creatorId, fileName, totalSize, totalChunks);

        Map<String, Object> response = new HashMap<>();
        response.put("uploadId", uploadId);
        response.put("message", "Upload session initialized");

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Upload a chunk",
               description = "Upload a single chunk of a large video file")
    @PostMapping("/upload/{uploadId}/chunk")
    public ResponseEntity<Map<String, Object>> uploadChunk(
            @PathVariable("uploadId") String uploadId,
            @RequestParam("chunkNumber") int chunkNumber,
            @RequestPart("chunk") MultipartFile chunk
    ) {
        try {
            chunkedUploadService.uploadChunk(uploadId, chunkNumber, chunk);
            ChunkedUploadSession session = chunkedUploadService.getSession(uploadId);

            Map<String, Object> response = new HashMap<>();
            response.put("chunkNumber", chunkNumber);
            response.put("progress", session.getProgress());
            response.put("uploaded", session.getUploadedSize());
            response.put("total", session.getTotalSize());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to upload chunk", e);
            return ResponseEntity.status(500).build();
        }
    }

    @Operation(summary = "Complete chunked upload",
               description = "Finalize the upload and process the video")
    @PostMapping("/upload/{uploadId}/complete")
    public ResponseEntity<?> completeChunkedUpload(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @PathVariable("uploadId") String uploadId,
            @RequestParam("title") @NotBlank String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "hashtags", required = false) List<String> hashtags,
            @RequestParam(value = "tags", required = false) List<String> tags,
            @RequestParam(value = "categoryBoxes", required = false) List<String> categoryBoxes,
            @RequestParam(value = "language", required = false) String language,
            @RequestParam(value = "visibility", required = false, defaultValue = "PUBLIC") String visibility,
            @RequestParam(value = "location", required = false) String location
    ) {
        // Security: Get creator ID from authenticated user
        if (authenticatedUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "Authentication required",
                            "message", "You must be logged in to complete upload"
                    ));
        }

        String creatorId = authenticatedUser.getUserId();

        try {
            // Complete the chunked upload to get the assembled file
            Path assembledFile = chunkedUploadService.completeUpload(uploadId);

            // Create the upload command
            UploadReelCommand command = new UploadReelCommand(
                    creatorId, title, description, hashtags, tags, categoryBoxes,
                    language, visibility, location
            );

            // Create a MultipartFile wrapper from the assembled file
            MultipartFile multipartFile = createMultipartFileFromPath(assembledFile);

            // Upload the reel using the standard upload flow
            ReelResponse created = applicationService.uploadReel(multipartFile, command);

            // Cleanup the chunked upload session
            chunkedUploadService.cleanupSession(uploadId);

            return ResponseEntity.created(URI.create("/media/reels/" + created.id())).body(created);
        } catch (Exception e) {
            log.error("Failed to complete chunked upload", e);
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * Helper method to create a MultipartFile from a Path
     */
    private MultipartFile createMultipartFileFromPath(Path filePath) throws IOException {
        byte[] content = Files.readAllBytes(filePath);
        String fileName = filePath.getFileName().toString();
        String contentType = Files.probeContentType(filePath);
        if (contentType == null) {
            contentType = "video/mp4";
        }

        final String finalContentType = contentType;
        final String finalFileName = fileName;

        return new MultipartFile() {
            @Override
            public String getName() {
                return "file";
            }

            @Override
            public String getOriginalFilename() {
                return finalFileName;
            }

            @Override
            public String getContentType() {
                return finalContentType;
            }

            @Override
            public boolean isEmpty() {
                return content.length == 0;
            }

            @Override
            public long getSize() {
                return content.length;
            }

            @Override
            public byte[] getBytes() {
                return content;
            }

            @Override
            public java.io.InputStream getInputStream() {
                return new java.io.ByteArrayInputStream(content);
            }

            @Override
            public void transferTo(java.io.File dest) throws IOException, IllegalStateException {
                Files.write(dest.toPath(), content);
            }
        };
    }

    @Operation(summary = "Get upload progress",
               description = "Check the progress of a chunked upload")
    @GetMapping("/upload/{uploadId}/progress")
    public ResponseEntity<Map<String, Object>> getUploadProgress(@PathVariable("uploadId") String uploadId) {
        ChunkedUploadSession session = chunkedUploadService.getSession(uploadId);
        if (session == null) {
            return ResponseEntity.notFound().build();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("uploadId", uploadId);
        response.put("progress", session.getProgress());
        response.put("uploaded", session.getUploadedSize());
        response.put("total", session.getTotalSize());
        response.put("chunksReceived", session.getChunks().size());
        response.put("totalChunks", session.getTotalChunks());
        response.put("status", session.getStatus());

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Cancel chunked upload",
               description = "Cancel an ongoing chunked upload")
    @DeleteMapping("/upload/{uploadId}")
    public ResponseEntity<Void> cancelChunkedUpload(@PathVariable("uploadId") String uploadId) {
        chunkedUploadService.cancelUpload(uploadId);
        return ResponseEntity.noContent().build();
    }

    // ========== SEARCH & DISCOVERY ENDPOINTS ==========

    @Operation(summary = "Search reels",
               description = "Search reels by keywords in title, description, or hashtags")
    @GetMapping("/search")
    public ResponseEntity<List<ReelResponse>> search(
            @RequestParam("q") @NotBlank String query,
            @RequestParam(value = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(value = "size", defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        List<ReelResponse> results = applicationService.searchReels(query, page, size);
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "Get trending reels",
               description = "Get trending reels based on recent engagement")
    @GetMapping("/trending")
    public ResponseEntity<List<ReelResponse>> trending(
            @RequestParam(value = "limit", defaultValue = "20") @Min(1) @Max(100) int limit
    ) {
        List<ReelResponse> trending = applicationService.getTrendingReels(limit);
        return ResponseEntity.ok(trending);
    }

    @Operation(summary = "Get reel analytics",
               description = "Get detailed analytics for a specific reel")
    @GetMapping("/{id}/analytics")
    public ResponseEntity<Map<String, Object>> getAnalytics(@PathVariable("id") Long id) {
        Map<String, Object> analytics = applicationService.getReelAnalytics(id);
        return ResponseEntity.ok(analytics);
    }
}

