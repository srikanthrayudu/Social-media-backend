package com.example.mlmodelv1.domain.service;

import com.example.mlmodelv1.domain.entity.Reel;
import com.example.mlmodelv1.domain.valueobject.RankingParameters;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Domain service for ranking operations.
 * Contains business logic that operates on multiple entities.
 */
@Service
public class RankingService {

    /**
     * Business rule: Sort reels by score in descending order.
     * Higher scores appear first.
     */
    public List<Reel> sortReelsByScore(List<Reel> reels) {
        List<Reel> sortedReels = new ArrayList<>(reels);
        sortedReels.sort(Comparator.comparingDouble(
            (Reel r) -> r.getScore() != null ? r.getScore() : 0.0
        ).reversed());
        return sortedReels;
    }

    /**
     * Validate that ranking inputs meet domain requirements.
     */
    public void validateRankingInput(List<Reel> reels, RankingParameters parameters) {
        if (reels == null || reels.isEmpty()) {
            throw new IllegalArgumentException("Cannot rank empty list of reels");
        }
        if (parameters == null) {
            throw new IllegalArgumentException("Ranking parameters are required");
        }
    }

    /**
     * Business logic: Prepare weighted features for a single reel.
     */
    public double[] prepareFeatures(Reel reel, RankingParameters parameters) {
        double[] weights = parameters.getWeightsArray();
        Map<String, Number> metrics = reel.getEngagementMetrics();

        return new double[] {
            metrics.get("views").doubleValue() * weights[0],
            metrics.get("likes").doubleValue() * weights[1],
            metrics.get("watchTime").doubleValue() * weights[2],
            metrics.get("shares").doubleValue() * weights[3]
        };
    }
}

