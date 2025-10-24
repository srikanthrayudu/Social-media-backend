package com.pm.feedservice.infrastructure.external;

import com.pm.feedservice.infrastructure.cache.CategoryWeightsStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.Map;

/**
 * Lightweight client for the user-service to fetch JSONB category weights.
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

    public Map<String, Double> fetchCategoryWeights(String userIdStr) {
        Long id;
        try {
            id = Long.parseLong(userIdStr);
        } catch (Exception e) {
            log.debug("User id '{}' is not a number; skipping category weights fetch", userIdStr);
            return Collections.emptyMap();
        }
        try {
            CategoryWeightsResponse resp = webClient.get()
                    .uri("/users/{id}/categories", id)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(CategoryWeightsResponse.class)
                    .blockOptional().orElse(null);
            Map<String, Double> cw = resp != null && resp.categoryWeights != null ? resp.categoryWeights : Collections.emptyMap();
            // Also return any locally updated copy (if present) to reflect latest push
            Map<String, Double> local = categoryWeightsStore.get(id);
            if (local != null && !local.isEmpty()) {
                cw = local;
            }
            log.debug("Fetched {} category weights for user {}", cw.size(), id);
            return cw;
        } catch (Exception e) {
            log.warn("Failed to fetch category weights for user {}: {}", id, e.getMessage());
            // Fallback to local cache, if any
            Map<String, Double> local = categoryWeightsStore.get(id);
            if (local != null && !local.isEmpty()) return local;
            return Collections.emptyMap();
        }
    }

    // Matches user-service DTO: { userId: number, categoryWeights: { "Tech": 0.5, ... } }
    private static class CategoryWeightsResponse {
        public Long userId;
        public Map<String, Double> categoryWeights;
    }
}
