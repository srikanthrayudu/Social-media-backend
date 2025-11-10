package com.pm.userservice.domain.preferences;

import com.pm.userservice.application.service.PreferencesService;
import com.pm.userservice.application.dto.PreferencesRequest;
import com.pm.userservice.application.dto.PreferencesResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/users/{userId}/preferences")
@Tag(name = "Preferences", description = "User preferences and category weights APIs")
public class PreferencesController {

    private final PreferencesService preferencesService;

    public PreferencesController(PreferencesService preferencesService) {
        this.preferencesService = preferencesService;
    }

    @GetMapping
    @Operation(summary = "Get user preferences including category weights")
    public PreferencesResponse getPreferences(@PathVariable Long userId) {
        return preferencesService.get(userId);
    }

    @PutMapping
    @Operation(summary = "Update user preferences (can include category weights)")
    public PreferencesResponse updatePreferences(
            @PathVariable Long userId,
            @RequestBody PreferencesRequest request) {
        return preferencesService.update(userId, request);
    }

    @GetMapping("/categories")
    @Operation(summary = "Get only category weights for a user")
    public Map<String, Double> getCategoryWeights(@PathVariable Long userId) {
        return preferencesService.getCategoryWeights(userId);
    }

    @PostMapping("/categories")
    @Operation(summary = "Update or replace category weights")
    public PreferencesResponse updateCategoryWeights(
            @PathVariable Long userId,
            @RequestBody CategoryWeightsUpdateRequest request) {
        boolean replace = request.replace != null ? request.replace : false;
        return preferencesService.updateCategoryWeights(userId, request.categoryWeights, replace);
    }

    public static class CategoryWeightsUpdateRequest {
        public Map<String, Double> categoryWeights;
        public Boolean replace;
    }
}

