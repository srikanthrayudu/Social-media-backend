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

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Double> weights = new HashMap<>();

    public CategoryWeights() {
    }

    public CategoryWeights(Map<String, Double> weights) {
        this.weights = weights != null ? new HashMap<>(weights) : new HashMap<>();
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

