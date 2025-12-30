package com.example.mlmodelv1.application.service;

import com.example.mlmodelv1.config.MlModelProperties;
import com.example.mlmodelv1.infrastructure.ml.ReelRankerModel;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Service;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.Random;

/**
 * Application service for training the ML model.
 * Encapsulates training logic and configuration.
 */
@Service
public class ModelTrainingService {

    private static final Logger log = System.getLogger(ModelTrainingService.class.getName());

    private final ReelRankerModel model;
    private final MlModelProperties.TrainingConfig trainingConfig;

    public ModelTrainingService(ReelRankerModel model, MlModelProperties properties) {
        this.model = model;
        this.trainingConfig = properties.training();
    }

    /**
     * Train model with synthetic data for demo purposes.
     * In production, this would load real training data.
     */
    @Observed(name = "ml.model.training", contextualName = "model-training")
    public void trainWithDummyData() {
        int nSamples = trainingConfig.samples();
        int epochs = trainingConfig.epochs();
        int seed = trainingConfig.seed();
        double learningRate = trainingConfig.learningRate();

        log.log(Level.INFO, "Training model with dummy data: {0} samples, {1} epochs", nSamples, epochs);

        Random random = new Random(seed);

        // Generate synthetic training data
        // Columns: views, likes, watchTime, shares (scaled by different factors)
        double[] scaleFactors = {5000, 500, 300, 50};
        double[][] features = new double[nSamples][4];
        double[] labels = new double[nSamples];

        for (int i = 0; i < nSamples; i++) {
            for (int j = 0; j < 4; j++) {
                features[i][j] = random.nextDouble() * scaleFactors[j];
            }
            // Target: weighted sum (views*0.2 + likes*0.3 + watchTime*0.4 + shares*0.1)
            labels[i] = features[i][0] * 0.2 + features[i][1] * 0.3 +
                       features[i][2] * 0.4 + features[i][3] * 0.1;
        }

        // Initialize and train model
        model.initialize(4);
        model.train(features, labels, epochs, learningRate);

        log.log(Level.INFO, "Model training completed successfully.");
    }
}
