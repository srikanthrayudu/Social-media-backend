package com.pm.feedservice.application.dto;

import java.util.Map;

/**
 * Request body to upsert/replace a user's category weights in Feed Service.
 */
public record CategoryWeightsUpdateRequest(
        Map<String, Double> categoryWeights,
        /**
         * If true, replaces the stored map entirely; otherwise merges/upserts provided
         * entries.
         */
        Boolean replace) {
}
