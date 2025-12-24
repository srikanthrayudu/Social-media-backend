package com.pm.feedservice.infrastructure.external;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.Map;

/**
 * Declarative HTTP client for user-service using Spring's @HttpExchange.
 * This is the modern replacement for imperative WebClient calls.
 */
@HttpExchange
public interface UserServiceHttpClient {

    /**
     * Fetch category weights for a user.
     */
    @GetExchange("/users/{id}/categories")
    CategoryWeightsResponse fetchCategoryWeights(@PathVariable("id") Long id);

    /**
     * Response DTO for category weights.
     */
    record CategoryWeightsResponse(
            Map<String, Double> categoryWeights
    ) {}
}

