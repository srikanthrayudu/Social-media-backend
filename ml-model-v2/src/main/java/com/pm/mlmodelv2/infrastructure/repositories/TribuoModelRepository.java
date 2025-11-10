package com.pm.mlmodelv2.infrastructure.repositories;

import com.pm.mlmodelv2.domain.repositories.IRankerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import org.tribuo.Model;
import org.tribuo.regression.Regressor;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Repository Implementation: TribuoModelRepository
 * Concrete implementation of IRankerRepository for Tribuo models.
 */
@Repository
public class TribuoModelRepository implements IRankerRepository {

    private static final Logger log = LoggerFactory.getLogger(TribuoModelRepository.class);

    @Value("${model.path:model/checkpoint.tribuo}")
    private String modelPath;

    private Model<Regressor> cachedModel;

    /**
     * Load the ranking model from disk or create new one.
     */
    @Override
    public Model<Regressor> loadModel() {
        if (cachedModel == null) {
            if (isModelTrained()) {
                try {
                    cachedModel = loadModelFromFile(modelPath);
                    log.info("Model loaded from: {}", modelPath);
                } catch (Exception e) {
                    log.warn("Could not load model from {}: {}", modelPath, e.getMessage());
                    cachedModel = null;
                }
            }
        }
        return cachedModel;
    }

    /**
     * Persist model to disk.
     */
    @Override
    public void saveModel(Model<Regressor> model, String path) {
        try {
            Files.createDirectories(Paths.get(path).getParent());
            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream(path))) {
                oos.writeObject(model);
            }
            log.info("Model saved to: {}", path);
        } catch (IOException e) {
            log.error("Error saving model to {}: {}", path, e.getMessage());
            throw new RuntimeException("Failed to save model", e);
        }
    }

    /**
     * Check if a trained model exists.
     */
    @Override
    public boolean isModelTrained() {
        return Files.exists(Paths.get(modelPath));
    }

    /**
     * Load model from file
     */
    @SuppressWarnings("unchecked")
    private Model<Regressor> loadModelFromFile(String path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
            return (Model<Regressor>) ois.readObject();
        }
    }

    /**
     * Set cached model (used after training)
     */
    public void setCachedModel(Model<Regressor> model) {
        this.cachedModel = model;
    }
}

