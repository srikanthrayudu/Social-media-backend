package com.pm.feedservice.infrastructure.webhook;

import com.pm.feedservice.infrastructure.cache.CategoryWeightsStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for receiving webhook events from other services.
 */
@RestController
@RequestMapping("/api/v1/internal/webhooks")
public class WebhookReceiverController {
    private static final Logger log = LoggerFactory.getLogger(WebhookReceiverController.class);

    private final CategoryWeightsStore categoryWeightsStore;
    private final WebhookSignatureValidator signatureValidator;

    public WebhookReceiverController(
            CategoryWeightsStore categoryWeightsStore,
            WebhookSignatureValidator signatureValidator) {
        this.categoryWeightsStore = categoryWeightsStore;
        this.signatureValidator = signatureValidator;
    }

    /**
     * Webhook endpoint for user category weights updates from user-service.
     */
    @PostMapping("/users/{userId}/categories")
    public ResponseEntity<WebhookResponse> handleCategoryWeightsUpdate(
            @PathVariable Long userId,
            @RequestBody CategoryWeightsWebhookPayload payload,
            @RequestHeader(value = "X-Webhook-Event", required = false) String eventType,
            @RequestHeader(value = "X-Webhook-Source", required = false) String source,
            @RequestHeader(value = "X-Webhook-ID", required = false) String eventId,
            @RequestHeader(value = "X-Webhook-Timestamp", required = false) String timestamp,
            @RequestHeader(value = "X-Webhook-Signature", required = false) String signature) {

        // Validate webhook signature
        if (!signatureValidator.validateSignature(signature, eventId, timestamp, eventType)) {
            log.warn("Webhook signature validation failed: eventId={}, source={}", eventId, source);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new WebhookResponse(false, "Invalid webhook signature"));
        }

        try {
            boolean replace = payload.replace() != null ? payload.replace() : false;

            if (replace) {
                categoryWeightsStore.replace(userId, payload.categoryWeights());
            } else {
                categoryWeightsStore.merge(userId, payload.categoryWeights());
            }

            log.info("Webhook processed: event={}, source={}, userId={}, replace={}, weights={}",
                    eventType, source, userId, replace,
                    payload.categoryWeights() != null ? payload.categoryWeights().size() : 0);

            return ResponseEntity.ok(new WebhookResponse(true, "Category weights updated successfully"));

        } catch (Exception e) {
            log.error("Error processing webhook: eventId={}, userId={}, error={}",
                    eventId, userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new WebhookResponse(false, "Error processing webhook: " + e.getMessage()));
        }
    }

    /**
     * Webhook endpoint for user profile updates.
     */
    @PostMapping("/users/{userId}/profile")
    public ResponseEntity<WebhookResponse> handleProfileUpdate(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> payload,
            @RequestHeader(value = "X-Webhook-Event", required = false) String eventType,
            @RequestHeader(value = "X-Webhook-Source", required = false) String source,
            @RequestHeader(value = "X-Webhook-ID", required = false) String eventId,
            @RequestHeader(value = "X-Webhook-Timestamp", required = false) String timestamp,
            @RequestHeader(value = "X-Webhook-Signature", required = false) String signature) {

        if (!signatureValidator.validateSignature(signature, eventId, timestamp, eventType)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new WebhookResponse(false, "Invalid webhook signature"));
        }

        log.info("Profile update webhook received: userId={}, eventId={}", userId, eventId);

        // TODO: Implement profile update handling if needed

        return ResponseEntity.ok(new WebhookResponse(true, "Profile update acknowledged"));
    }

    /**
     * Webhook endpoint for user deletion/deactivation.
     */
    @PostMapping("/users/{userId}/deleted")
    public ResponseEntity<WebhookResponse> handleUserDeleted(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> payload,
            @RequestHeader(value = "X-Webhook-Event", required = false) String eventType,
            @RequestHeader(value = "X-Webhook-Source", required = false) String source,
            @RequestHeader(value = "X-Webhook-ID", required = false) String eventId,
            @RequestHeader(value = "X-Webhook-Timestamp", required = false) String timestamp,
            @RequestHeader(value = "X-Webhook-Signature", required = false) String signature) {

        if (!signatureValidator.validateSignature(signature, eventId, timestamp, eventType)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new WebhookResponse(false, "Invalid webhook signature"));
        }

        try {
            // Clear category weights for deleted user
            categoryWeightsStore.remove(userId);

            log.info("User deletion webhook processed: userId={}, eventId={}", userId, eventId);

            return ResponseEntity.ok(new WebhookResponse(true, "User data cleaned up"));

        } catch (Exception e) {
            log.error("Error processing user deletion webhook: userId={}, error={}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new WebhookResponse(false, "Error processing deletion: " + e.getMessage()));
        }
    }

    // DTOs
    public record CategoryWeightsWebhookPayload(
            Map<String, Double> categoryWeights,
            Boolean replace,
            Double totalWeight,      // Expected to be 100
            Boolean isNormalized,    // Should always be true from user-service
            String eventId,
            String eventType,
            String timestamp) {
    }

    public record WebhookResponse(boolean success, String message) {
    }
}
