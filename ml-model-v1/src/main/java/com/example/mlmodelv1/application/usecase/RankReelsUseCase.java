package com.example.mlmodelv1.application.usecase;

import com.example.mlmodelv1.domain.entity.Reel;
import com.example.mlmodelv1.domain.service.RankingService;
import com.example.mlmodelv1.domain.valueobject.RankingParameters;
import com.example.mlmodelv1.infrastructure.ml.ReelRankerModel;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Use case for ranking a list of reels based on ML model predictions.
 * Orchestrates domain logic and infrastructure concerns.
 */
@Service
public class RankReelsUseCase {


    private final ReelRankerModel model;
    private final RankingService rankingService;

    public RankReelsUseCase(ReelRankerModel model, RankingService rankingService) {
        this.model = model;
        this.rankingService = rankingService;
    }

    /**
     * Execute the ranking use case.
     *
     * @param reels      List of reels to rank
     * @param parameters Ranking parameters with weights
     * @return Sorted list of reels with assigned scores
     */
    @Observed(name = "ml.ranking.execute", contextualName = "rank-reels")
    public List<Reel> execute(List<Reel> reels, RankingParameters parameters) {
        // Validation (domain logic)
        if (reels == null || reels.isEmpty()) {
            return new ArrayList<>();
        }

        rankingService.validateRankingInput(reels, parameters);

        // Feature engineering (domain service)
        double[][] features = new double[reels.size()][];
        for (int i = 0; i < reels.size(); i++) {
            features[i] = rankingService.prepareFeatures(reels.get(i), parameters);
        }

        // ML inference (infrastructure concern, but orchestrated here)
        double[] scores = model.predict(features);

        // Assign scores to domain entities
        for (int i = 0; i < reels.size(); i++) {
            reels.get(i).assignScore(scores[i]);
        }

        // Sort using domain service
        return rankingService.sortReelsByScore(reels);
    }
}
