package com.example.mlmodelv1.presentation.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for the ML Model service.
 * Uses Java 25 pattern matching and switch expressions.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = System.getLogger(GlobalExceptionHandler.class.getName());

    /**
     * Handle exceptions using pattern matching switch expression.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, ?>> handleException(Exception ex) {
        return switch (ex) {
            case IllegalArgumentException e -> handleIllegalArgument(e);
            case MethodArgumentNotValidException e -> handleValidation(e);
            case RuntimeException e -> handleRuntime(e);
            default -> handleUnknown(ex);
        };
    }

    private ResponseEntity<Map<String, ?>> handleIllegalArgument(IllegalArgumentException ex) {
        log.log(Level.WARNING, "Validation error: {0}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                Map.of("error", "Bad Request", "detail", ex.getMessage())
        );
    }

    private ResponseEntity<Map<String, ?>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();

        // Pattern matching for instanceof
        for (ObjectError error : ex.getBindingResult().getAllErrors()) {
            if (error instanceof FieldError fieldError) {
                errors.put(fieldError.getField(), fieldError.getDefaultMessage());
            }
        }

        log.log(Level.WARNING, "Validation errors: {0}", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                Map.of("error", "Validation Failed", "details", errors)
        );
    }

    private ResponseEntity<Map<String, ?>> handleRuntime(RuntimeException ex) {
        log.log(Level.ERROR, "Internal server error: {0}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Map.of("error", "Internal Server Error", "detail", "An unexpected error occurred")
        );
    }

    private ResponseEntity<Map<String, ?>> handleUnknown(Exception ex) {
        log.log(Level.ERROR, "Unexpected error: {0}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Map.of("error", "Internal Server Error", "detail", "An unexpected error occurred")
        );
    }
}
