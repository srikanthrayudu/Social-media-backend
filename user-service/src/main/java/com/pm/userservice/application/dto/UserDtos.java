package com.pm.userservice.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public class UserDtos {
    public record UserResponse(Long id, String name, String email, String username,
                               String avatarUrl, boolean demoUser, Instant createdAt, Instant updatedAt) {}

    public static class CreateUserRequest {
        @NotBlank @Size(max = 100)
        public String name;
        @NotBlank @Email
        public String email;
        @NotBlank @Size(max = 50)
        public String username;
        @Size(max = 1024)
        public String avatarUrl;
        public boolean demoUser;
    }

    public static class UpdateUserRequest {
        @NotBlank @Size(max = 100)
        public String name;
        @Size(max = 1024)
        public String avatarUrl;
        public Boolean demoUser;
    }

    public record PreferencesResponse(Long userId, String language, boolean notificationsEnabled, String theme,
                                      String otherSettingsJson, Instant updatedAt) {}

    public static class UpdatePreferencesRequest {
        public String language;
        public Boolean notificationsEnabled;
        public String theme;
        public String otherSettingsJson;
    }

    // Existing priority DTOs kept for backward-compatibility (not used by categories endpoints)
    public record PriorityItem(String category, double weight, Instant lastUpdated) {}
    public record PriorityResponse(Long userId, List<PriorityItem> priorities) {}
    public static class UpdatePriorityRequest { public List<PriorityUpsertItem> priorities; }
    public static class PriorityUpsertItem { public String category; public double weight; }
    public static class UpdateWeightRequest { public double weight; }

    // New JSONB-based categories DTOs
    public record CategoryWeightsResponse(Long userId, Map<String, Double> categoryWeights) {}
    public static class UpdateCategoryWeightsRequest {
        public Map<String, Double> categoryWeights;
        public Boolean replace; // if true, replaces entirely; else merges/upserts provided entries
    }
}

