package com.example.mlmodelv1.config;

import com.example.mlmodelv1.application.service.ModelTrainingService;
import com.example.mlmodelv1.infrastructure.ml.ReelRankerModel;
import io.micrometer.observation.annotation.Observed;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;

/**
 * Application startup configuration.
 * Initializes and trains the ML model on startup.
 */
@Component
public class ModelInitializer implements CommandLineRunner {

    private static final Logger log = System.getLogger(ModelInitializer.class.getName());

    private final ModelTrainingService modelTrainingService;
    private final ReelRankerModel reelRankerModel;
    private final MlModelProperties properties;

    public ModelInitializer(ModelTrainingService modelTrainingService,
                           ReelRankerModel reelRankerModel,
                           MlModelProperties properties) {
        this.modelTrainingService = modelTrainingService;
        this.reelRankerModel = reelRankerModel;
        this.properties = properties;
    }

    @Override
    @Observed(name = "ml.model.initialization", contextualName = "model-init")
    public void run(String... args) {
        log.log(Level.INFO, "Initializing ML Model Service...");

        // Initialize the model
        reelRankerModel.initialize(4);

        if (!properties.model().skipDummyTrain()) {
            log.log(Level.INFO, "Training model with dummy data...");
            modelTrainingService.trainWithDummyData();
        } else {
            log.log(Level.INFO, "Skipping dummy training as per configuration.");
            reelRankerModel.setTrained(true);
        }

        log.log(Level.INFO, "ML Model Service initialized successfully.");
    }
}
