package com.example.mlmodelv1.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for the ML Model service.
 * Type-safe configuration using Java 25 records.
 */
@ConfigurationProperties(prefix = "ml-model")
public record MlModelProperties(
        ModelConfig model,
        TrainingConfig training,
        CorsConfig cors
) {
    /**
     * Model storage configuration.
     */
    public record ModelConfig(
            String path,
            boolean skipDummyTrain
    ) {
        public ModelConfig {
            if (path == null || path.isBlank()) {
                path = "model/checkpoint.ser";
            }
        }
    }

    /**
     * Training configuration.
     */
    public record TrainingConfig(
            int seed,
            int samples,
            int epochs,
            double learningRate
    ) {
        public TrainingConfig {
            if (seed <= 0) {
                seed = 1337;
            }
            if (samples <= 0) {
                samples = 100;
            }
            if (epochs <= 0) {
                epochs = 100;
            }
            if (learningRate <= 0) {
                learningRate = 0.01;
            }
        }
    }

    /**
     * CORS configuration.
     */
    public record CorsConfig(
            String allowedOrigins
    ) {
        public CorsConfig {
            if (allowedOrigins == null || allowedOrigins.isBlank()) {
                allowedOrigins = "*";
            }
        }
    }

    public MlModelProperties {
        if (model == null) {
            model = new ModelConfig("model/checkpoint.ser", false);
        }
        if (training == null) {
            training = new TrainingConfig(1337, 100, 100, 0.01);
        }
        if (cors == null) {
            cors = new CorsConfig("*");
        }
    }
}

