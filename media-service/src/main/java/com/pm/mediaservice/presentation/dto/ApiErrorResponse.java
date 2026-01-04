package com.pm.mediaservice.presentation.dto;

import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Standard API error response DTO for consistent error handling.
 *
 * <p>This record provides a uniform error response structure across all endpoints.
 * It follows REST API best practices for error responses.</p>
 *
 * <p>Example JSON response:</p>
 * <pre>{@code
 * {
 *   "timestamp": "2026-01-14T10:30:00Z",
 *   "status": 400,
 *   "error": "Bad Request",
 *   "message": "Validation failed",
 *   "path": "/api/v1/media/posts",
 *   "details": {
 *     "title": ["Title is required"],
 *     "content": ["Content must not exceed 10000 characters"]
 *   }
 * }
 * }</pre>
 *
 * @param timestamp When the error occurred (ISO-8601 format via Jackson config)
 * @param status    HTTP status code
 * @param error     HTTP status reason phrase
 * @param message   Human-readable error message
 * @param path      Request path that caused the error
 * @param details   Additional error details (e.g., field validation errors)
 */
public record ApiErrorResponse(
    Instant timestamp,
    int status,
    String error,
    String message,
    @Nullable String path,
    @Nullable Map<String, List<String>> details
) {
    /**
     * Create an error response without details.
     */
    public static ApiErrorResponse of(int status, String error, String message, String path) {
        return new ApiErrorResponse(Instant.now(), status, error, message, path, null);
    }

    /**
     * Create an error response with validation details.
     */
    public static ApiErrorResponse withDetails(int status, String error, String message,
                                                String path, Map<String, List<String>> details) {
        return new ApiErrorResponse(Instant.now(), status, error, message, path, details);
    }

    /**
     * Create a 400 Bad Request response.
     */
    public static ApiErrorResponse badRequest(String message, String path) {
        return of(400, "Bad Request", message, path);
    }

    /**
     * Create a 401 Unauthorized response.
     */
    public static ApiErrorResponse unauthorized(String message, String path) {
        return of(401, "Unauthorized", message, path);
    }

    /**
     * Create a 403 Forbidden response.
     */
    public static ApiErrorResponse forbidden(String message, String path) {
        return of(403, "Forbidden", message, path);
    }

    /**
     * Create a 404 Not Found response.
     */
    public static ApiErrorResponse notFound(String message, String path) {
        return of(404, "Not Found", message, path);
    }

    /**
     * Create a 500 Internal Server Error response.
     */
    public static ApiErrorResponse internalError(String message, String path) {
        return of(500, "Internal Server Error", message, path);
    }
}

