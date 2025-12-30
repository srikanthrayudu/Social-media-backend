package com.example.mlmodelv1.infrastructure.repository;

import com.example.mlmodelv1.config.MlModelProperties;
import com.example.mlmodelv1.domain.repository.RankerRepository;
import com.example.mlmodelv1.infrastructure.ml.ReelRankerModel;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Repository implementation for managing the ReelRanker model.
 * Implements persistence and loading of trained models.
 */
@Repository
public class DjlModelRepository implements RankerRepository {

    private static final Logger log = System.getLogger(DjlModelRepository.class.getName());

    private final ReelRankerModel reelRankerModel;
    private final String modelPath;

    public DjlModelRepository(ReelRankerModel reelRankerModel, MlModelProperties properties) {
        this.reelRankerModel = reelRankerModel;
        this.modelPath = properties.model().path();
    }

    @Override
    @Observed(name = "ml.model.load", contextualName = "model-load")
    public Object loadModel() {
        try {
            Path path = Paths.get(modelPath);
            if (Files.exists(path)) {
                reelRankerModel.loadModel(modelPath);
            } else {
                log.log(Level.INFO, "No existing model found at {0}. Creating new model.", modelPath);
                reelRankerModel.initialize(4);
            }
        } catch (IOException | ClassNotFoundException e) {
            log.log(Level.ERROR, "Error loading model: {0}", e.getMessage());
            reelRankerModel.initialize(4);
        }
        return reelRankerModel;
    }

    @Override
    @Observed(name = "ml.model.save", contextualName = "model-save")
    public void saveModel(Object model, String path) {
        try {
            // Create directory if it doesn't exist
            Path dirPath = Paths.get(path).getParent();
            if (dirPath != null && !Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
            reelRankerModel.saveModel(path);
        } catch (IOException e) {
            log.log(Level.ERROR, "Error saving model: {0}", e.getMessage());
            throw new RuntimeException("Failed to save model", e);
        }
    }

    @Override
    public boolean isModelTrained() {
        return reelRankerModel.isTrained();
    }
}
