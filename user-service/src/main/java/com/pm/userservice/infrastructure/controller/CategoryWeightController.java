package com.pm.userservice.infrastructure.controller;

import com.pm.userservice.application.service.CategoryWeightService;
import com.pm.userservice.domain.preferences.UserCategoryWeight;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for normalized category weight management.
 * Provides endpoints for managing user content category preferences.
 */
@RestController
@RequestMapping("/api/v1/users/{userId}/category-weights")
@Tag(name = "Category Weights", description = "Manage user content category preferences")
public class CategoryWeightController {

    private final CategoryWeightService categoryWeightService;

    public CategoryWeightController(CategoryWeightService categoryWeightService) {
        this.categoryWeightService = categoryWeightService;
    }

    @GetMapping
    @Operation(summary = "Get category weights", description = "Get all category weights for a user")
    public ResponseEntity<CategoryWeightsResponse> getCategoryWeights(@PathVariable Long userId) {
        Map<String, Double> weights = categoryWeightService.getCategoryWeights(userId);
        return ResponseEntity.ok(new CategoryWeightsResponse(userId, weights));
    }

    @GetMapping("/detailed")
    @Operation(summary = "Get detailed category weights", description = "Get category weights with interaction data")
    public ResponseEntity<DetailedCategoryWeightsResponse> getDetailedCategoryWeights(@PathVariable Long userId) {
        List<UserCategoryWeight> weights = categoryWeightService.getCategoryWeightEntities(userId);
        List<CategoryWeightDetail> details = weights.stream()
                .map(w -> new CategoryWeightDetail(
                        w.getCategoryCode(),
                        w.getWeightAsDouble(),
                        w.getInteractionCount(),
                        w.getLastInteractionAt() != null ? w.getLastInteractionAt().toString() : null,
                        w.getUpdatedAt().toString()
                ))
                .toList();
        double totalWeight = details.stream().mapToDouble(CategoryWeightDetail::weight).sum();
        return ResponseEntity.ok(new DetailedCategoryWeightsResponse(userId, details, totalWeight));
    }

    @GetMapping("/top")
    @Operation(summary = "Get top categories", description = "Get top N categories by weight")
    public ResponseEntity<List<CategoryWeightDetail>> getTopCategories(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "5") int limit) {
        List<UserCategoryWeight> weights = categoryWeightService.getTopCategories(userId, limit);
        List<CategoryWeightDetail> details = weights.stream()
                .map(w -> new CategoryWeightDetail(
                        w.getCategoryCode(),
                        w.getWeightAsDouble(),
                        w.getInteractionCount(),
                        w.getLastInteractionAt() != null ? w.getLastInteractionAt().toString() : null,
                        w.getUpdatedAt().toString()
                ))
                .toList();
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{categoryCode}")
    @Operation(summary = "Update single category weight", description = "Update weight for a specific category")
    public ResponseEntity<CategoryWeightDetail> updateWeight(
            @PathVariable Long userId,
            @PathVariable String categoryCode,
            @RequestBody UpdateWeightRequest request) {
        UserCategoryWeight weight = categoryWeightService.updateWeight(userId, categoryCode, request.weight());
        return ResponseEntity.ok(new CategoryWeightDetail(
                weight.getCategoryCode(),
                weight.getWeightAsDouble(),
                weight.getInteractionCount(),
                weight.getLastInteractionAt() != null ? weight.getLastInteractionAt().toString() : null,
                weight.getUpdatedAt().toString()
        ));
    }

    @PatchMapping
    @Operation(summary = "Update multiple category weights", description = "Merge/update multiple category weights")
    public ResponseEntity<CategoryWeightsResponse> updateWeights(
            @PathVariable Long userId,
            @RequestBody UpdateCategoryWeightsRequest request) {
        Map<String, Double> weights = categoryWeightService.updateWeights(userId, request.categoryWeights());
        return ResponseEntity.ok(new CategoryWeightsResponse(userId, weights));
    }

    @PutMapping
    @Operation(summary = "Replace all category weights", description = "Replace all category weights with new values")
    public ResponseEntity<CategoryWeightsResponse> replaceWeights(
            @PathVariable Long userId,
            @RequestBody UpdateCategoryWeightsRequest request) {
        Map<String, Double> weights = categoryWeightService.replaceWeights(userId, request.categoryWeights());
        return ResponseEntity.ok(new CategoryWeightsResponse(userId, weights));
    }

    @PostMapping("/{categoryCode}/interaction")
    @Operation(summary = "Record category interaction", description = "Record an interaction with a category for ML weight updates. Will auto-normalize weights.")
    public ResponseEntity<Void> recordInteraction(
            @PathVariable Long userId,
            @PathVariable String categoryCode) {
        categoryWeightService.recordInteraction(userId, categoryCode);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/initialize")
    @Operation(summary = "Initialize default weights", description = "Initialize default weights for all categories (equal distribution summing to 100)")
    public ResponseEntity<CategoryWeightsResponse> initializeDefaultWeights(@PathVariable Long userId) {
        categoryWeightService.initializeDefaultWeights(userId);
        Map<String, Double> weights = categoryWeightService.getCategoryWeights(userId);
        return ResponseEntity.ok(new CategoryWeightsResponse(userId, weights, 100.0, true));
    }

    @PostMapping("/normalize")
    @Operation(summary = "Normalize weights", description = "Normalize all weights to sum to exactly 100")
    public ResponseEntity<CategoryWeightsResponse> normalizeWeights(@PathVariable Long userId) {
        categoryWeightService.normalizeWeights(userId);
        Map<String, Double> weights = categoryWeightService.getCategoryWeights(userId);
        return ResponseEntity.ok(new CategoryWeightsResponse(userId, weights, 100.0, true));
    }

    @GetMapping("/validation")
    @Operation(summary = "Validate weights", description = "Check if weights sum to 100")
    public ResponseEntity<WeightsValidationResponse> validateWeights(@PathVariable Long userId) {
        boolean isValid = categoryWeightService.areWeightsNormalized(userId);
        double sum = categoryWeightService.getWeightsSum(userId).doubleValue();
        return ResponseEntity.ok(new WeightsValidationResponse(userId, sum, 100.0, isValid));
    }

    @DeleteMapping("/{categoryCode}")
    @Operation(summary = "Delete category weight", description = "Delete a specific category weight (will affect normalization)")
    public ResponseEntity<Void> deleteWeight(
            @PathVariable Long userId,
            @PathVariable String categoryCode) {
        categoryWeightService.deleteWeight(userId, categoryCode);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @Operation(summary = "Delete all category weights", description = "Delete all category weights for a user")
    public ResponseEntity<Void> deleteAllWeights(@PathVariable Long userId) {
        categoryWeightService.deleteAllWeights(userId);
        return ResponseEntity.noContent().build();
    }

    // ==================== DTO RECORDS ====================

    public record CategoryWeightsResponse(Long userId, Map<String, Double> categoryWeights, Double totalWeight, Boolean isNormalized) {
        public CategoryWeightsResponse(Long userId, Map<String, Double> categoryWeights) {
            this(userId, categoryWeights, categoryWeights.values().stream().mapToDouble(Double::doubleValue).sum(), true);
        }
    }
    public record DetailedCategoryWeightsResponse(Long userId, List<CategoryWeightDetail> weights, Double totalWeight) {}
    public record CategoryWeightDetail(String categoryCode, double weight, Long interactionCount,
                                       String lastInteractionAt, String updatedAt) {}
    public record UpdateWeightRequest(double weight) {}
    public record UpdateCategoryWeightsRequest(Map<String, Double> categoryWeights) {}
    public record WeightsValidationResponse(Long userId, Double currentSum, Double expectedSum, Boolean isValid) {}
}

