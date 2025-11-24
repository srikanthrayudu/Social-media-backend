package com.pm.userservice.domain.preferences;

import jakarta.persistence.Embeddable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashMap;
import java.util.Map;

/**
 * Embedded value object representing category weights for user personalization
 */
@Embeddable
public class CategoryWeights {

    /**
     * All 15 platform categories
     */
    private static final String[] DEFAULT_CATEGORIES = {
        "Photography", "Technology", "Travel", "Food", "Fashion",
        "Gaming", "Sports", "Health", "Education", "ArtAndDesign",
        "Business", "Music", "Science", "Politics", "Lifestyle"
    };

    /**
     * Equal weight for each category (1.0 / 15 = ~0.0667)
     */
    private static final double EQUAL_WEIGHT = 1.0 / DEFAULT_CATEGORIES.length;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Double> weights = new HashMap<>();

    /**
     * Creates CategoryWeights with equal distribution across all 15 categories
     */
    public CategoryWeights() {
        this.weights = createEquallyDistributedWeights();
    }

    public CategoryWeights(Map<String, Double> weights) {
        this.weights = weights != null ? new HashMap<>(weights) : createEquallyDistributedWeights();
    }

    /**
     * Creates a map with all 15 categories equally weighted
     */
    private static Map<String, Double> createEquallyDistributedWeights() {
        Map<String, Double> defaultWeights = new HashMap<>();
        for (String category : DEFAULT_CATEGORIES) {
            defaultWeights.put(category, EQUAL_WEIGHT);
        }
        return defaultWeights;
    }

    /**
     * Creates CategoryWeights with default equal distribution
     */
    public static CategoryWeights withDefaults() {
        return new CategoryWeights();
    }

    public Map<String, Double> getWeights() {
        return weights;
    }

    public void setWeights(Map<String, Double> weights) {
        this.weights = weights != null ? weights : new HashMap<>();
    }

    public void updateWeight(String category, Double weight) {
        if (category != null && !category.isBlank()) {
            this.weights.put(category, weight);
        }
    }

    public void removeWeight(String category) {
        this.weights.remove(category);
    }

    public void clear() {
        this.weights.clear();
    }

    public void replaceAll(Map<String, Double> newWeights) {
        this.weights.clear();
        if (newWeights != null) {
            this.weights.putAll(newWeights);
        }
    }

    public Map<String, Double> getCopy() {
        return new HashMap<>(this.weights);
    }
}

