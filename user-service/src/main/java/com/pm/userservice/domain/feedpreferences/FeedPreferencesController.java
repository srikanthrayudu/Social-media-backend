package com.pm.userservice.domain.feedpreferences;

import com.pm.userservice.application.service.CategoryWeightService;
import com.pm.userservice.application.service.PreferencesService;
import com.pm.userservice.application.dto.PreferencesRequest;
import com.pm.userservice.application.dto.PreferencesResponse;
import com.pm.userservice.domain.preferences.UserCategoryWeight;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Feed Preferences Controller
 * Manages all feed-related preferences including:
 * - Content category weights
 * - Feed algorithm preferences
 * - Content filtering
 * - Explore page preferences
 */
@RestController
@RequestMapping("/api/v1/users/feed-preferences")
@Tag(name = "Feed Preferences", description = "User feed and content preferences management")
public class FeedPreferencesController {

    private final PreferencesService preferencesService;
    private final CategoryWeightService categoryWeightService;

    public FeedPreferencesController(PreferencesService preferencesService,
                                     CategoryWeightService categoryWeightService) {
        this.preferencesService = preferencesService;
        this.categoryWeightService = categoryWeightService;
    }

    // ==================== GENERAL FEED PREFERENCES ====================

    @GetMapping("/{userId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get feed preferences", description = "Get all feed preferences for a user")
    public ResponseEntity<FeedPreferencesResponse> getFeedPreferences(@PathVariable Long userId) {
        PreferencesResponse preferences = preferencesService.get(userId);
        Map<String, Double> categoryWeights = categoryWeightService.getCategoryWeights(userId);

        return ResponseEntity.ok(new FeedPreferencesResponse(
                userId,
                categoryWeights,
                preferences.language(),
                preferences.notificationsEnabled(),
                true,  // showSuggestedPosts default
                true,  // showRecommendedAccounts default
                "STANDARD" // sensitiveContentFilter default
        ));
    }

    @PutMapping("/{userId}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Update feed preferences", description = "Update feed algorithm preferences")
    public ResponseEntity<FeedPreferencesResponse> updateFeedPreferences(
            @PathVariable Long userId,
            @RequestBody FeedPreferencesRequest request) {

        // Update general preferences if provided
        if (request.language() != null || request.notificationsEnabled() != null) {
            PreferencesRequest prefRequest = new PreferencesRequest(
                    request.language(),
                    request.notificationsEnabled(),
                    null, // theme
                    null, // otherSettingsJson
                    null, // categoryWeights
                    null  // replace
            );
            preferencesService.update(userId, prefRequest);
        }

        // Update category weights if provided
        if (request.categoryWeights() != null && !request.categoryWeights().isEmpty()) {
            categoryWeightService.updateWeights(userId, request.categoryWeights());
        }

        return ResponseEntity.ok(getFeedPreferencesInternal(userId));
    }

    // ==================== CATEGORY WEIGHTS ====================

    @GetMapping("/{userId}/categories")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get category weights", description = "Get content category weight preferences")
    public ResponseEntity<CategoryWeightsResponse> getCategoryWeights(@PathVariable Long userId) {
        Map<String, Double> weights = categoryWeightService.getCategoryWeights(userId);
        double totalWeight = weights.values().stream().mapToDouble(Double::doubleValue).sum();
        return ResponseEntity.ok(new CategoryWeightsResponse(userId, weights, totalWeight));
    }

    @PutMapping("/{userId}/categories")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Replace category weights", description = "Replace all category weights")
    public ResponseEntity<CategoryWeightsResponse> replaceCategoryWeights(
            @PathVariable Long userId,
            @RequestBody Map<String, Double> categoryWeights) {
        Map<String, Double> weights = categoryWeightService.replaceWeights(userId, categoryWeights);
        double totalWeight = weights.values().stream().mapToDouble(Double::doubleValue).sum();
        return ResponseEntity.ok(new CategoryWeightsResponse(userId, weights, totalWeight));
    }

    @PatchMapping("/{userId}/categories")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Update category weights", description = "Merge/update category weights")
    public ResponseEntity<CategoryWeightsResponse> updateCategoryWeights(
            @PathVariable Long userId,
            @RequestBody Map<String, Double> categoryWeights) {
        Map<String, Double> weights = categoryWeightService.updateWeights(userId, categoryWeights);
        double totalWeight = weights.values().stream().mapToDouble(Double::doubleValue).sum();
        return ResponseEntity.ok(new CategoryWeightsResponse(userId, weights, totalWeight));
    }

    @GetMapping("/{userId}/categories/top")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Get top categories", description = "Get top N preferred content categories")
    public ResponseEntity<List<CategoryWeightDetail>> getTopCategories(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "5") int limit) {
        List<UserCategoryWeight> weights = categoryWeightService.getTopCategories(userId, limit);
        List<CategoryWeightDetail> details = weights.stream()
                .map(w -> new CategoryWeightDetail(
                        w.getCategoryCode(),
                        w.getWeightAsDouble(),
                        w.getInteractionCount().intValue(),
                        w.getLastInteractionAt() != null ? w.getLastInteractionAt().toString() : null
                ))
                .toList();
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{userId}/categories/{categoryCode}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Update single category", description = "Update weight for a specific category")
    public ResponseEntity<CategoryWeightDetail> updateSingleCategory(
            @PathVariable Long userId,
            @PathVariable String categoryCode,
            @RequestBody CategoryWeightRequest request) {
        UserCategoryWeight weight = categoryWeightService.updateWeight(userId, categoryCode, request.weight());
        return ResponseEntity.ok(new CategoryWeightDetail(
                weight.getCategoryCode(),
                weight.getWeightAsDouble(),
                weight.getInteractionCount().intValue(),
                weight.getLastInteractionAt() != null ? weight.getLastInteractionAt().toString() : null
        ));
    }

    @PostMapping("/{userId}/categories/{categoryCode}/boost")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Boost category", description = "Record interaction to boost category weight")
    public ResponseEntity<Void> boostCategory(
            @PathVariable Long userId,
            @PathVariable String categoryCode) {
        categoryWeightService.recordInteraction(userId, categoryCode);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{userId}/categories/reset")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Reset categories", description = "Reset all category weights to default")
    public ResponseEntity<CategoryWeightsResponse> resetCategoryWeights(@PathVariable Long userId) {
        categoryWeightService.initializeDefaultWeights(userId);
        Map<String, Double> weights = categoryWeightService.getCategoryWeights(userId);
        double totalWeight = weights.values().stream().mapToDouble(Double::doubleValue).sum();
        return ResponseEntity.ok(new CategoryWeightsResponse(userId, weights, totalWeight));
    }

    // ==================== HELPER METHODS ====================

    private FeedPreferencesResponse getFeedPreferencesInternal(Long userId) {
        PreferencesResponse preferences = preferencesService.get(userId);
        Map<String, Double> categoryWeights = categoryWeightService.getCategoryWeights(userId);

        return new FeedPreferencesResponse(
                userId,
                categoryWeights,
                preferences.language(),
                preferences.notificationsEnabled(),
                true,
                true,
                "STANDARD"
        );
    }

    // ==================== DTOs ====================

    public record FeedPreferencesResponse(
            Long userId,
            Map<String, Double> categoryWeights,
            String language,
            Boolean notificationsEnabled,
            Boolean showSuggestedPosts,
            Boolean showRecommendedAccounts,
            String sensitiveContentFilter) {}

    public record FeedPreferencesRequest(
            Map<String, Double> categoryWeights,
            String language,
            Boolean notificationsEnabled,
            Boolean showSuggestedPosts,
            Boolean showRecommendedAccounts,
            String sensitiveContentFilter) {}

    public record CategoryWeightsResponse(
            Long userId,
            Map<String, Double> categoryWeights,
            Double totalWeight) {}

    public record CategoryWeightDetail(
            String categoryCode,
            Double weight,
            Integer interactionCount,
            String lastInteractionAt) {}

    public record CategoryWeightRequest(Double weight) {}
}
