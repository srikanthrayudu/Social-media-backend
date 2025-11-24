package com.pm.userservice.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class UserDtos {
    public record UserResponse(Long id, String name, String email, String username,
                               String avatarUrl, String bio, String pronouns, String websiteLink,
                               String displayName, String gender, String phoneNumber, LocalDate dateOfBirth,
                               List<String> storyHighlights, Integer postsCount, Integer reelsCount,
                               Integer followersCount, Integer followingCount,
                               boolean demoUser, Instant createdAt, Instant updatedAt) {}

    public static class CreateUserRequest {
        // Optional: If provided, use this ID instead of auto-generating
        // This allows Auth Service to sync users with matching IDs
        public Long id;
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
        @Size(max = 500)
        public String bio;
        @Size(max = 50)
        public String pronouns;
        @Size(max = 500)
        public String websiteLink;
        @Size(max = 100)
        public String displayName;
        @Size(max = 50)
        public String gender;
        @Size(max = 255)
        public String phoneNumber;
        public LocalDate dateOfBirth;
        public List<String> storyHighlights;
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

    public record PriorityItem(String category, double weight, Instant lastUpdated) {}
    public record PriorityResponse(Long userId, List<PriorityItem> priorities) {}
    public static class UpdatePriorityRequest { public List<PriorityUpsertItem> priorities; }
    public static class PriorityUpsertItem { public String category; public double weight; }
    public static class UpdateWeightRequest { public double weight; }

    public record CategoryWeightsResponse(Long userId, Map<String, Double> categoryWeights) {}
    public static class UpdateCategoryWeightsRequest {
        public Map<String, Double> categoryWeights;
        public Boolean replace;
    }
}

