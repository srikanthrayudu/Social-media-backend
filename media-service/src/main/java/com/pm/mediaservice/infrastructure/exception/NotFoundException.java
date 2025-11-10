package com.pm.mediaservice.infrastructure.exception;

/**
 * Thrown when a requested resource (e.g., Reel) cannot be found.
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}

