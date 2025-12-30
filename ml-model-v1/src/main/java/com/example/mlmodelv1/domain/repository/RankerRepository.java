package com.example.mlmodelv1.domain.repository;

/**
 * Repository interface for ML model management.
 * Follows the Repository pattern from DDD.
 */
public interface RankerRepository {

    /**
     * Load the trained ranking model.
     */
    Object loadModel();

    /**
     * Persist the model to storage.
     */
    void saveModel(Object model, String path);

    /**
     * Check if model is trained and ready.
     */
    boolean isModelTrained();
}

