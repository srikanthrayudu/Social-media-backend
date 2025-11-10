package com.pm.mlmodelv2.domain.repositories;

import org.tribuo.Model;
import org.tribuo.regression.Regressor;

/**
 * Repository Interface: RankerRepository
 * Abstract interface for ML model persistence and loading.
 * Follows the Repository pattern from DDD.
 */
public interface IRankerRepository {
    /**
     * Load the trained ranking model
     */
    Model<Regressor> loadModel();

    /**
     * Persist the model to storage
     */
    void saveModel(Model<Regressor> model, String path);

    /**
     * Check if model is trained and ready
     */
    boolean isModelTrained();
}

