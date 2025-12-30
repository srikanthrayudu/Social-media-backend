package com.example.mlmodelv1.domain.valueobject;

/**
 * Sealed interface representing the result of model operations.
 * Uses Java 25 sealed types for exhaustive pattern matching.
 */
public sealed interface ModelOperationResult {

    /**
     * Successful operation result.
     */
    record Success(String message, long durationMs) implements ModelOperationResult {}

    /**
     * Failed operation result.
     */
    record Failure(String error, Exception cause) implements ModelOperationResult {}

    /**
     * Operation in progress.
     */
    record InProgress(String status, int percentComplete) implements ModelOperationResult {}

    /**
     * Check if operation was successful using pattern matching.
     */
    default boolean isSuccess() {
        return this instanceof Success;
    }

    /**
     * Get message using switch expression pattern matching.
     */
    default String getMessage() {
        return switch (this) {
            case Success s -> s.message();
            case Failure f -> f.error();
            case InProgress p -> p.status();
        };
    }
}

