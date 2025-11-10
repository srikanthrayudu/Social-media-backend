package com.pm.mlmodelv2;

import com.pm.mlmodelv2.application.services.ModelTrainingService;
import com.pm.mlmodelv2.infrastructure.repositories.TribuoModelRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.tribuo.Model;
import org.tribuo.regression.Regressor;

/**
 * Main Application Entry Point
 * Spring Boot application with DDD architecture.
 * Equivalent to FastAPI main.py
 */
@SpringBootApplication
public class MlModelV2Application {

    private static final Logger log = LoggerFactory.getLogger(MlModelV2Application.class);

    public static void main(String[] args) {
        SpringApplication.run(MlModelV2Application.class, args);
    }

    /**
     * Initialize model training on startup
     */
    @Bean
    public CommandLineRunner initModel(
            ModelTrainingService trainingService,
            TribuoModelRepository modelRepository,
            @Value("${training.skip-dummy:false}") boolean skipDummyTrain
    ) {
        return args -> {
            log.info("Initializing ML model...");

            if (!skipDummyTrain) {
                Model<Regressor> model = trainingService.trainWithDummyData();
                log.info("Model training completed and cached");
            } else {
                Model<Regressor> model = modelRepository.loadModel();
                if (model != null) {
                    log.info("Model loaded from disk");
                } else {
                    log.warn("No trained model available. Training with dummy data...");
                    trainingService.trainWithDummyData();
                }
            }

            log.info("ML model initialization complete");
        };
    }
}

