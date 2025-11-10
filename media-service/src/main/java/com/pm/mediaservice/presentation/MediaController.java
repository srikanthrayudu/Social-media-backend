package com.pm.mediaservice.presentation;

import com.pm.mediaservice.application.dto.RecordInteractionCommand;
import com.pm.mediaservice.application.dto.ReelResponse;
import com.pm.mediaservice.application.dto.UploadReelCommand;
import com.pm.mediaservice.application.service.ReelApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/media/reels")
@Validated
@Tag(name = "Reels", description = "Upload and retrieve reels")
public class MediaController {

    private final ReelApplicationService applicationService;

    public MediaController(ReelApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    /**
     * Upload a new reel. Accepts multipart/form-data with the video file and metadata fields.
     */
    @Operation(summary = "Upload a reel", description = "Uploads a video and generates a thumbnail")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReelResponse> upload(
            @Parameter(description = "Video file to upload") @RequestPart("file") MultipartFile file,
            @RequestParam("creatorId") @NotBlank String creatorId,
            @RequestParam("title") @NotBlank String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "hashtags", required = false) List<String> hashtags,
            @RequestParam(value = "tags", required = false) List<String> tags,
            @RequestParam(value = "categoryBoxes", required = false) List<String> categoryBoxes,
            @RequestParam(value = "language", required = false) String language,
            @RequestParam(value = "visibility", required = false, defaultValue = "PUBLIC") String visibility,
            @RequestParam(value = "location", required = false) String location
    ) {
        UploadReelCommand command = new UploadReelCommand(
                creatorId, title, description, hashtags, tags, categoryBoxes,
                language, visibility, location
        );
        ReelResponse created = applicationService.uploadReel(file, command);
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
}


