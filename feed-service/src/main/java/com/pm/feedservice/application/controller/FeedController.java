package com.pm.feedservice.application.controller;

import com.pm.feedservice.application.dto.FeedItemDto;
import com.pm.feedservice.application.dto.FeedItemMapper;
import com.pm.feedservice.application.dto.ReelDto;
import com.pm.feedservice.application.dto.ReelMapper;
import com.pm.feedservice.application.dto.InteractionRequest;
import com.pm.feedservice.application.dto.CategoryWeightsUpdateRequest;
import com.pm.feedservice.domain.content.FeedItem;
import com.pm.feedservice.domain.content.Reel;
import com.pm.feedservice.application.feed.CombinedFeedService;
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
@RequestMapping("/v1/feed")
@Validated
@Tag(name = "Feed", description = "Ranked feed API")
public class FeedController {
    private static final Logger log = LoggerFactory.getLogger(FeedController.class);

    private final FeedService feedService;
    private final CombinedFeedService combinedFeedService;
    private final RecommendationService recommendationService;
    private final InteractionService interactionService;
    private final CategoryWeightsStore categoryWeightsStore;

    public FeedController(FeedService feedService, CombinedFeedService combinedFeedService,
                         RecommendationService recommendationService,
                         InteractionService interactionService, CategoryWeightsStore categoryWeightsStore) {
        this.feedService = feedService;
        this.combinedFeedService = combinedFeedService;
        this.recommendationService = recommendationService;
        this.interactionService = interactionService;
        this.categoryWeightsStore = categoryWeightsStore;
    }

    @Operation(summary = "Get combined home feed", description = "Returns a ranked list of both reels and posts for the home page")
    @GetMapping("/home")
    public ResponseEntity<List<FeedItemDto>> getHomeFeed(
            @Parameter(description = "User identifier") @RequestParam("userId") @NotBlank String userId,
            @Parameter(description = "Number of items to return (1-200)") @RequestParam(value = "count", defaultValue = "20") @Min(1) @Max(200) int count
    ) {
        long start = System.currentTimeMillis();
        log.info("Received home feed request userId={}, count={}", userId, count);
        List<FeedItem> feed = combinedFeedService.getCombinedFeed(userId, count);
        List<FeedItemDto> body = feed.stream().map(FeedItemMapper::toDto).collect(Collectors.toList());
        log.info("Responding with {} feed items ({} reels, {} posts) in {} ms",
                body.size(),
                feed.stream().filter(FeedItem::isReel).count(),
                feed.stream().filter(FeedItem::isPost).count(),
                System.currentTimeMillis() - start);
        return ResponseEntity.ok(body);
    }

    @Operation(summary = "Get reels-only feed", description = "Returns a ranked list of reels only (for reels page)")
    @GetMapping("/reels")
    public ResponseEntity<List<ReelDto>> getReelsFeed(
            @Parameter(description = "User identifier") @RequestParam("userId") @NotBlank String userId,
            @Parameter(description = "Number of items to return (1-200)") @RequestParam(value = "count", defaultValue = "100") @Min(1) @Max(200) int count
    ) {
        long start = System.currentTimeMillis();
        log.info("Received reels feed request userId={}, count={}", userId, count);
        List<Reel> feed = feedService.getFeed(userId, count);
        List<ReelDto> body = feed.stream().map(ReelMapper::toDto).collect(Collectors.toList());
        log.info("Responding with {} reels in {} ms", body.size(), System.currentTimeMillis() - start);
        return ResponseEntity.ok(body);
    }

    @Operation(summary = "Get ranked feed (legacy)", description = "Returns a ranked list of reels for the given user. Use /home or /reels instead.")
    @GetMapping
    public ResponseEntity<List<ReelDto>> getFeed(
            @Parameter(description = "User identifier") @RequestParam("userId") @NotBlank String userId,
            @Parameter(description = "Number of items to return (1-200)") @RequestParam(value = "count", defaultValue = "100") @Min(1) @Max(200) int count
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
            @Parameter(description = "Number of items to return (1-200)") @RequestParam(value = "count", defaultValue = "100") @Min(1) @Max(200) int count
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

