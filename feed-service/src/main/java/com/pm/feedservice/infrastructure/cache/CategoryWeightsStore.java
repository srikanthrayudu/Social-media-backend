package com.pm.feedservice.infrastructure.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory store for user category weights in Feed Service.
 * Weights are stored as percentages (0-100) and should sum to 100.
 * In production, back this with Redis or a database table.
 */
@Component
public class CategoryWeightsStore {
    private static final Logger log = LoggerFactory.getLogger(CategoryWeightsStore.class);
    private static final double TOTAL_WEIGHT = 100.0;
    private static final double TOLERANCE = 0.01;

    private final Map<Long, Map<String, Double>> store = new ConcurrentHashMap<>();

    /**
     * Get category weights for a user
     */
    public Map<String, Double> get(Long userId) {
        return store.getOrDefault(userId, Collections.emptyMap());
    }

    /**
     * Replace all category weights for a user.
     * Validates that weights sum to 100.
     */
    public void replace(Long userId, Map<String, Double> newMap) {
        if (newMap == null || newMap.isEmpty()) {
            store.put(userId, new HashMap<>());
            log.info("Feed Service: cleared category weights for user {}", userId);
            return;
        }

        Map<String, Double> normalized = normalizeIfNeeded(newMap);
        store.put(userId, new ConcurrentHashMap<>(normalized));

        double sum = normalized.values().stream().mapToDouble(Double::doubleValue).sum();
        log.info("Feed Service: replaced category weights for user {} with {} entries, sum={}",
            userId, normalized.size(), sum);
    }

    /**
     * Merge/update category weights for a user.
     * After merge, weights are normalized to sum to 100.
     */
    public void merge(Long userId, Map<String, Double> patch) {
        if (patch == null || patch.isEmpty()) return;

        Map<String, Double> current = new HashMap<>(store.getOrDefault(userId, Collections.emptyMap()));

        for (Map.Entry<String, Double> e : patch.entrySet()) {
            if (e.getKey() == null || e.getKey().isBlank()) continue;
            current.put(e.getKey(), e.getValue());
        }

        // Normalize after merge to ensure sum is 100
        Map<String, Double> normalized = normalizeIfNeeded(current);
        store.put(userId, new ConcurrentHashMap<>(normalized));

        double sum = normalized.values().stream().mapToDouble(Double::doubleValue).sum();
        log.info("Feed Service: merged category weights for user {} now {} entries, sum={}",
            userId, normalized.size(), sum);
    }

    /**
     * Remove all weights for a user
     */
    public void remove(Long userId) {
        store.remove(userId);
        log.info("Feed Service: removed category weights for user {}", userId);
    }

    /**
     * Check if user has category weights stored
     */
    public boolean hasWeights(Long userId) {
        return store.containsKey(userId) && !store.get(userId).isEmpty();
    }

    /**
     * Get the sum of all weights for a user
     */
    public double getWeightsSum(Long userId) {
        Map<String, Double> weights = store.get(userId);
        if (weights == null || weights.isEmpty()) return 0.0;
        return weights.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    /**
     * Check if weights are properly normalized (sum to 100)
     */
    public boolean areWeightsNormalized(Long userId) {
        double sum = getWeightsSum(userId);
        return Math.abs(sum - TOTAL_WEIGHT) < TOLERANCE;
    }

    /**
     * Get weight for a specific category
     */
    public Double getWeight(Long userId, String category) {
        Map<String, Double> weights = store.get(userId);
        if (weights == null) return null;
        return weights.get(category);
    }

    /**
     * Normalize weights to sum to 100 if they don't already
     */
    private Map<String, Double> normalizeIfNeeded(Map<String, Double> weights) {
        if (weights == null || weights.isEmpty()) return new HashMap<>();

        double sum = weights.values().stream().mapToDouble(Double::doubleValue).sum();

        // If already normalized (within tolerance), return as-is
        if (Math.abs(sum - TOTAL_WEIGHT) < TOLERANCE) {
            return new HashMap<>(weights);
        }

        // If sum is 0, can't normalize
        if (sum == 0) {
            log.warn("Cannot normalize weights with sum=0, returning as-is");
            return new HashMap<>(weights);
        }

        // Normalize to 100
        Map<String, Double> normalized = new HashMap<>();
        double runningSum = 0.0;
        String lastKey = null;

        for (Map.Entry<String, Double> e : weights.entrySet()) {
            lastKey = e.getKey();
            double normalizedValue = (e.getValue() / sum) * TOTAL_WEIGHT;
            normalized.put(e.getKey(), normalizedValue);
            runningSum += normalizedValue;
        }

        // Adjust last entry to ensure exact sum of 100
        if (lastKey != null && Math.abs(runningSum - TOTAL_WEIGHT) > 0.0001) {
            double lastValue = normalized.get(lastKey);
            normalized.put(lastKey, lastValue + (TOTAL_WEIGHT - runningSum));
        }

        log.debug("Normalized weights from sum={} to sum=100", sum);
        return normalized;
    }
}


