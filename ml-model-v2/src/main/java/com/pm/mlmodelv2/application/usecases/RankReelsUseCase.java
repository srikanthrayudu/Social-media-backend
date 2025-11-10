package com.pm.mlmodelv2.application.usecases;

import com.pm.mlmodelv2.domain.entities.Reel;
import com.pm.mlmodelv2.domain.services.RankingService;
import com.pm.mlmodelv2.domain.valueobjects.RankingParameters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.tribuo.*;
import org.tribuo.regression.Regressor;

import java.util.*;

/**
 * Use Case: Rank Reels
 * Application service that orchestrates the reel ranking workflow.
 */
@Component
public class RankReelsUseCase {

    private static final Logger log = LoggerFactory.getLogger(RankReelsUseCase.class);

    private final RankingService rankingService;

    public RankReelsUseCase(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    /**
     * Execute the ranking use case.
     *
     * @param reels List of reels to rank
     * @param parameters Ranking parameters with weights
     * @param model The trained ML model
     * @return Sorted list of reels with assigned scores
     */
    public List<Reel> execute(List<Reel> reels, RankingParameters parameters, Model<Regressor> model) {
        if (reels == null || reels.isEmpty()) {
            return Collections.emptyList();
        }

        rankingService.validateRankingInput(reels, parameters);

        if (model == null) {
            throw new IllegalStateException("ML model is not available");
        }

        List<Example<Regressor>> examples = new ArrayList<>();

        for (Reel reel : reels) {
            double[] featureVector = rankingService.prepareFeatures(reel, parameters);

            Example<Regressor> example = new ArrayExample<>(
                    new Regressor("score", 0.0),
                    new String[]{"views", "likes", "watchTime", "shares"},
                    featureVector
            );

            examples.add(example);
        }

        for (int i = 0; i < reels.size(); i++) {
            Prediction<Regressor> prediction = model.predict(examples.get(i));
            double score = prediction.getOutput().getValues()[0].getValue();
            reels.get(i).assignScore(score);
        }

        List<Reel> rankedReels = rankingService.sortReelsByScore(reels);

        log.info("Ranked {} reels", rankedReels.size());

        return rankedReels;
    }
}

