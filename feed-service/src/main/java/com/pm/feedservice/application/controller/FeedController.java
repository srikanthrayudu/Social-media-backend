package com.pm.feedservice.application.controller;

import com.pm.feedservice.application.dto.ReelDto;
import com.pm.feedservice.application.dto.ReelMapper;
import com.pm.feedservice.application.dto.InteractionRequest;
import com.pm.feedservice.application.dto.CategoryWeightsUpdateRequest;
import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.application.feed.FeedService;
import com.pm.feedservice.application.recommendation.RecommendationService;
import com.pm.feedservice.application.interaction.InteractionService;
import com.pm.feedservice.infrastructure.cache.CategoryWeightsStore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller to serve ranked feed requests.
 */
@RestController
@RequestMapping
@Validated
@Tag(name = "Feed", description = "Ranked feed API")
public class FeedController {
    private static final Logger log = LoggerFactory.getLogger(FeedController.class);

    private final FeedService feedService;
    private final RecommendationService recommendationService;
    private final InteractionService interactionService;
    private final CategoryWeightsStore categoryWeightsStore;

    public FeedController(FeedService feedService, RecommendationService recommendationService,
                         InteractionService interactionService, CategoryWeightsStore categoryWeightsStore) {
        this.feedService = feedService;
        this.recommendationService = recommendationService;
        this.interactionService = interactionService;
        this.categoryWeightsStore = categoryWeightsStore;
    }

    @Operation(summary = "Get ranked feed", description = "Returns a ranked list of reels for the given user")
    @GetMapping("/feed")
    public ResponseEntity<List<ReelDto>> getFeed(
            @Parameter(description = "User identifier") @RequestParam("userId") @NotBlank String userId,
            @Parameter(description = "Number of items to return") @RequestParam(value = "count", defaultValue = "20") @Min(1) @Max(100) int count
    ) {
        long start = System.currentTimeMillis();
        log.info("Received feed request userId={}, count={}", userId, count);
        List<Reel> feed = feedService.getFeed(userId, count);
        List<ReelDto> body = feed.stream().map(ReelMapper::toDto).collect(Collectors.toList());
        log.info("Responding with {} reels in {} ms", body.size(), System.currentTimeMillis() - start);
        return ResponseEntity.ok(body);
    }

    @Operation(summary = "Get recommendations", description = "Returns recommended reels for the user")
    @GetMapping("/recommend")
    public ResponseEntity<List<ReelDto>> recommend(
            @Parameter(description = "User identifier") @RequestParam("userId") @NotBlank String userId,
            @Parameter(description = "Number of items to return") @RequestParam(value = "count", defaultValue = "20") @Min(1) @Max(100) int count
    ) {
        long start = System.currentTimeMillis();
        log.info("Received recommend request userId={}, count={}", userId, count);
        List<Reel> feed = recommendationService.getRecommendations(userId, count);
        List<ReelDto> body = feed.stream().map(ReelMapper::toDto).collect(Collectors.toList());
        log.info("Responding with {} recommendations in {} ms", body.size(), System.currentTimeMillis() - start);
        return ResponseEntity.ok(body);
    }

    @Operation(summary = "Record interaction", description = "Records a user interaction with a reel for analytics/ranking")
    @PostMapping("/interaction")
    public ResponseEntity<Void> recordInteraction(@Valid @RequestBody InteractionRequest request) {
        interactionService.recordInteraction(request);
        return ResponseEntity.accepted().build();
    }

    @Operation(summary = "Upsert user category weights (webhook from User Service)")
    @PostMapping("/users/{userId}/categories")
    public ResponseEntity<Void> upsertUserCategories(
            @PathVariable("userId") Long userId,
            @RequestBody CategoryWeightsUpdateRequest req,
            @RequestHeader(value = "X-Webhook-Event", required = false) String webhookEvent,
            @RequestHeader(value = "X-Webhook-Source", required = false) String webhookSource
    ) {
        boolean replace = req != null && req.replace != null ? req.replace : false;
        if (replace) {
            categoryWeightsStore.replace(userId, req != null ? req.categoryWeights : null);
        } else {
            categoryWeightsStore.merge(userId, req != null ? req.categoryWeights : null);
        }
        log.info("Webhook received: event={}, source={}, user={}, replace={}",
                 webhookEvent, webhookSource, userId, replace);
        return ResponseEntity.accepted().build();
    }
}

