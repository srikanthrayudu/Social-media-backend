package com.pm.mlmodelv2.domain.services;

import com.pm.mlmodelv2.domain.entities.Reel;
import com.pm.mlmodelv2.domain.valueobjects.RankingParameters;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Domain Service: RankingService
 * Encapsulates core ranking business logic that doesn't belong to a single entity.
 */
@Service
public class RankingService {

    /**
     * Business rule: Sort reels by score in descending order.
     * Higher scores appear first.
     */
    public List<Reel> sortReelsByScore(List<Reel> reels) {
        return reels.stream()
                .sorted(Comparator.comparing(Reel::getScore,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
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
        Map<String, Double> metrics = reel.getEngagementMetrics();

        return new double[]{
                metrics.get("views") * weights[0],
                metrics.get("likes") * weights[1],
                metrics.get("watchTime") * weights[2],
                metrics.get("shares") * weights[3]
        };
    }
}

