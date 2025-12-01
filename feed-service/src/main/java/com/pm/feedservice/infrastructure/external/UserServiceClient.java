package com.pm.feedservice.infrastructure.external;

import com.pm.feedservice.application.dto.UserMetadataDto;
import com.pm.feedservice.infrastructure.cache.CategoryWeightsStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Client for the user-service to fetch user metadata including category weights.
 * Provides user data needed for personalized feed generation.
 */
@Component
public class UserServiceClient {
    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);

    private final WebClient webClient;
    private final CategoryWeightsStore categoryWeightsStore;

    @Autowired
    public UserServiceClient(@Qualifier("userWebClient") WebClient webClient, CategoryWeightsStore categoryWeightsStore) {
        this.webClient = webClient;
        this.categoryWeightsStore = categoryWeightsStore;
    }

    // Backward-compatible constructor used in unit tests where a store isn't provided
    public UserServiceClient(WebClient webClient) {
        this.webClient = webClient;
        this.categoryWeightsStore = new CategoryWeightsStore();
    }

    /**
     * Fetch complete user metadata including ID and category weights.
     *
     * @param userIdStr User ID as string
     * @return UserMetadataDto containing user ID and category weights
     */
    public UserMetadataDto fetchUserMetadata(String userIdStr) {
        Long id;
        try {
            id = Long.parseLong(userIdStr);
        } catch (Exception e) {
            log.debug("User id '{}' is not a number; returning default metadata", userIdStr);
            return new UserMetadataDto(null, createDefaultWeights());
        }

        try {
            CategoryWeightsResponse resp = webClient.get()
                    .uri("/users/{id}/categories", id)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(CategoryWeightsResponse.class)
                    .blockOptional().orElse(null);

            Map<String, Double> cw = resp != null && resp.categoryWeights != null
                ? resp.categoryWeights : createDefaultWeights();

            // Check for locally updated weights (reflects latest push)
            Map<String, Double> local = categoryWeightsStore.get(id);
            if (local != null && !local.isEmpty()) {
                cw = local;
            }

            log.debug("Fetched user metadata for user {} with {} category weights", id, cw.size());
            return new UserMetadataDto(id, cw);

        } catch (Exception e) {
            log.warn("Failed to fetch user metadata for user {}: {}", id, e.getMessage());
            Map<String, Double> local = categoryWeightsStore.get(id);
            if (local != null && !local.isEmpty()) {
                return new UserMetadataDto(id, local);
            }
            return new UserMetadataDto(id, createDefaultWeights());
        }
    }

    /**
     * Fetch category weights for a user (legacy method for backward compatibility).
     */
    public Map<String, Double> fetchCategoryWeights(String userIdStr) {
        UserMetadataDto metadata = fetchUserMetadata(userIdStr);
        return metadata.getCategoryWeights() != null ? metadata.getCategoryWeights() : Collections.emptyMap();
    }

    /**
     * Create default equal weights for all categories.
     */
    private Map<String, Double> createDefaultWeights() {
        String[] categories = {
            "Photography", "Technology", "Travel", "Food", "Fashion",
            "Gaming", "Sports", "Health", "Education", "ArtAndDesign",
            "Business", "Music", "Science", "Politics", "Lifestyle"
        };

        Map<String, Double> weights = new HashMap<>();
        double equalWeight = 1.0 / categories.length;
        for (String category : categories) {
            weights.put(category, equalWeight);
        }
        return weights;
    }

    private static class CategoryWeightsResponse {
        public Long userId;
        public Map<String, Double> categoryWeights;
    }
}
