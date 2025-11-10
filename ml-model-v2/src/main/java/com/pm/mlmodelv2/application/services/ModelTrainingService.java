package com.pm.mlmodelv2.application.services;

import com.pm.mlmodelv2.infrastructure.ml.ReelRankerConfig;
import com.pm.mlmodelv2.infrastructure.repositories.TribuoModelRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.tribuo.*;
import org.tribuo.provenance.SimpleDataSourceProvenance;
import org.tribuo.regression.Regressor;
import org.tribuo.regression.RegressionFactory;

import java.util.*;

/**
 * Application Service: Model Training Service
 * Handles model training operations.
 */
@Service
public class ModelTrainingService {

    private static final Logger log = LoggerFactory.getLogger(ModelTrainingService.class);

    private final TribuoModelRepository modelRepository;

    @Value("${training.dummy.samples:100}")
    private int numSamples;

    @Value("${training.dummy.seed:1337}")
    private long seed;

    public ModelTrainingService(TribuoModelRepository modelRepository) {
        this.modelRepository = modelRepository;
    }

    /**
     * Train model with synthetic data for demo purposes.
     * In production, this would load real training data.
     */
    public Model<Regressor> trainWithDummyData() {
        log.info("Starting model training with {} samples", numSamples);

        Random random = new Random(seed);

        MutableDataset<Regressor> dataset = new MutableDataset<>(
                new SimpleDataSourceProvenance("DummyTrainingData", new RegressionFactory())
        );

        for (int i = 0; i < numSamples; i++) {
            double views = random.nextDouble() * 5000;
            double likes = random.nextDouble() * 500;
            double watchTime = random.nextDouble() * 300;
            double shares = random.nextDouble() * 50;

            double target = views * 0.2 + likes * 0.3 + watchTime * 0.4 + shares * 0.1;

            Example<Regressor> example = new ArrayExample<>(
                    new Regressor("score", target),
                    new String[]{"views", "likes", "watchTime", "shares"},
                    new double[]{views, likes, watchTime, shares}
            );

            dataset.add(example);
        }

        log.info("Training dataset created with {} examples", dataset.size());

        Trainer<Regressor> trainer = ReelRankerConfig.createTrainer();
        Model<Regressor> model = trainer.train(dataset);

        log.info("Model training completed successfully");

        modelRepository.setCachedModel(model);

        return model;
    }
}

