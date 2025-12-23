package com.example.socialgraphservice.infrastructure.integration.webhook;

import com.example.socialgraphservice.domain.model.UserId;
import com.example.socialgraphservice.domain.repository.SocialGraphRepository;
import com.example.socialgraphservice.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Webhook Handler for Auth and User Sync Events
 *
 * INTEGRATION LAYER:
 * - Receives events from Auth Service (user registration/deletion)
 * - Receives events from User Service (profile updates)
 * - Keeps social graph in sync with user lifecycle
 */
@RestController
@RequestMapping("/internal")
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    private final UserRepository userRepository;
    private final SocialGraphRepository socialGraphRepository;

    @Value("${webhook.auth-secret:production-auth-webhook-secret-2025}")
    private String authWebhookSecret;

    @Value("${webhook.user-sync-secret:production-user-sync-webhook-secret-2025}")
    private String userSyncWebhookSecret;

    public WebhookController(UserRepository userRepository,
                            SocialGraphRepository socialGraphRepository) {
        this.userRepository = userRepository;
        this.socialGraphRepository = socialGraphRepository;
    }

    /**
     * Handle Auth Service Events (user registration/deletion)
     */
    @PostMapping("/auth-events")
    public ResponseEntity<Map<String, String>> handleAuthEvent(
            @RequestHeader(value = "X-Webhook-Secret", required = false) String webhookSecret,
            @RequestBody Map<String, Object> event) {

        // Validate webhook secret
        if (!authWebhookSecret.equals(webhookSecret)) {
            log.warn("Invalid webhook secret for auth event");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Invalid webhook secret"));
        }

        String eventType = (String) event.get("eventType");
        String userId = (String) event.get("userId");

        log.info("Received auth event: {} for user: {}", eventType, userId);

        try {
            switch (eventType) {
                case "USER_REGISTERED":
                    handleUserRegistered(userId, event);
                    break;
                case "USER_DELETED":
                    handleUserDeleted(userId);
                    break;
                default:
                    log.debug("Ignoring auth event type: {}", eventType);
            }

            return ResponseEntity.ok(Map.of("status", "processed"));
        } catch (Exception e) {
            log.error("Error processing auth event: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Handle User Service Sync Events (profile updates)
     */
    @PostMapping("/user-sync")
    public ResponseEntity<Map<String, String>> handleUserSyncEvent(
            @RequestHeader(value = "X-Webhook-Secret", required = false) String webhookSecret,
            @RequestBody Map<String, Object> event) {

        // Validate webhook secret
        if (!userSyncWebhookSecret.equals(webhookSecret)) {
            log.warn("Invalid webhook secret for user sync event");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Invalid webhook secret"));
        }

        String eventType = (String) event.get("eventType");
        String userId = (String) event.get("userId");

        log.info("Received user sync event: {} for user: {}", eventType, userId);

        try {
            switch (eventType) {
                case "USER_CREATED":
                    handleUserCreated(userId, event);
                    break;
                case "USER_DELETED":
                    handleUserDeleted(userId);
                    break;
                case "USER_UPDATED":
                    // For profile updates, we don't need to do anything in social graph
                    log.debug("User profile updated for {}, no action needed", userId);
                    break;
                default:
                    log.debug("Ignoring user sync event type: {}", eventType);
            }

            return ResponseEntity.ok(Map.of("status", "processed"));
        } catch (Exception e) {
            log.error("Error processing user sync event: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Handle user registration - initialize graph node
     */
    private void handleUserRegistered(String userId, Map<String, Object> event) {
        UserId userIdObj = UserId.of(userId);

        // Check if user already exists in graph
        if (!userRepository.exists(userIdObj)) {
            var user = com.example.socialgraphservice.domain.model.User.create(userIdObj);
            userRepository.save(user);
            log.info("Created graph node for new user: {}", userId);
        }
    }

    /**
     * Handle user creation from User Service
     */
    private void handleUserCreated(String userId, Map<String, Object> event) {
        handleUserRegistered(userId, event);
    }

    /**
     * Handle user deletion - cleanup all relationships
     */
    private void handleUserDeleted(String userId) {
        UserId userIdObj = UserId.of(userId);

        // Remove all edges in the graph
        socialGraphRepository.removeAllEdges(userIdObj);

        // Remove user node
        userRepository.delete(userIdObj);

        log.info("Removed user {} from social graph", userId);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}

