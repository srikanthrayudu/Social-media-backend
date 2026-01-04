package com.pm.feedservice.infrastructure.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.OffsetDateTime;
import java.util.stream.Collectors;

/**
 * Centralized exception handling for REST endpoints.
 * Returns consistent JSON error bodies with minimal details for clients.
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> onConstraintViolation(ConstraintViolationException ex, HttpServletRequest req) {
        String message = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining("; "));
        log.warn("Validation failed: {}", message);
        return build(HttpStatus.BAD_REQUEST, "Validation failed", message, req);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> onMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpServletRequest req) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("Bean validation failed: {}", message);
        return build(HttpStatus.BAD_REQUEST, "Validation failed", message, req);
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> onBadRequest(Exception ex, HttpServletRequest req) {
        log.warn("Bad request: {}", ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, "Bad request", ex.getMessage(), req);
    }

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<ApiError> onUpstreamError(RestClientResponseException ex, HttpServletRequest req) {
        log.warn("Upstream service error: status={}, body={}", ex.getStatusCode().value(), ex.getResponseBodyAsString());
        return build(HttpStatus.BAD_GATEWAY, "Upstream service error", "External service responded with error", req);
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ApiError> onUpstreamRequestError(ResourceAccessException ex, HttpServletRequest req) {
        log.warn("Upstream service request error: {}", ex.getMessage());
        return build(HttpStatus.GATEWAY_TIMEOUT, "Upstream timeout", "External service request failed or timed out", req);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> onUnhandled(Exception ex, HttpServletRequest req) {
        log.error("Unhandled exception: {}", ex.getMessage(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error", "An unexpected error occurred", req);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String error, String message, HttpServletRequest req) {
        ApiError body = new ApiError(
                OffsetDateTime.now(),
                status.value(),
                error,
                message,
                req.getRequestURI()
        );
        return ResponseEntity.status(status).body(body);
    }

    /**
     * Immutable API error response DTO.
     *
     * Note: Date formatting is handled by Jackson configuration
     * (SerializationFeature.WRITE_DATES_AS_TIMESTAMPS = false)
     * which outputs ISO-8601 format automatically.
     * No @JsonFormat annotation needed.
     */
    public record ApiError(
            OffsetDateTime timestamp,
            int status,
            String error,
            String message,
            String path
    ) {}
}

