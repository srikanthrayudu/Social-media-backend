package com.example.socialgraphservice.infrastructure.integration.webhook;

import com.example.socialgraphservice.domain.model.UserId;
import com.example.socialgraphservice.domain.repository.SocialGraphRepository;
import com.example.socialgraphservice.domain.repository.UserRepository;
import com.example.socialgraphservice.infrastructure.config.SocialGraphIntegrationProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
@RequestMapping("/api/v1/internal")
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    private final UserRepository userRepository;
    private final SocialGraphRepository socialGraphRepository;
    private final String authWebhookSecret;
    private final String userSyncWebhookSecret;

    public WebhookController(UserRepository userRepository,
            SocialGraphRepository socialGraphRepository,
            SocialGraphIntegrationProperties properties) {
        this.userRepository = userRepository;
        this.socialGraphRepository = socialGraphRepository;
        this.authWebhookSecret = properties.webhook().authSecret();
        this.userSyncWebhookSecret = properties.webhook().userSyncSecret();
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
                case "USER_REGISTERED" -> handleUserRegistered(userId, event);
                case "USER_DELETED" -> handleUserDeleted(userId);
                default -> log.debug("Ignoring auth event type: {}", eventType);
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
                case "USER_CREATED" -> handleUserCreated(userId, event);
                case "USER_DELETED" -> handleUserDeleted(userId);
                case "USER_UPDATED" -> {
                    // For profile updates, we don't need to do anything in social graph
                    log.debug("User profile updated for {}, no action needed", userId);
                }
                default -> log.debug("Ignoring user sync event type: {}", eventType);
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
     * Handle User Relationship Events (block/unblock/restrict from user-service)
     * This syncs the normalized block/restrict data from user-service to social-graph
     */
    @PostMapping("/user-relationships")
    public ResponseEntity<Map<String, String>> handleUserRelationshipEvent(
            @RequestHeader(value = "X-Webhook-Secret", required = false) String webhookSecret,
            @RequestHeader(value = "X-Webhook-Event", required = false) String eventType,
            @RequestBody Map<String, Object> event) {

        // Validate webhook secret
        if (!userSyncWebhookSecret.equals(webhookSecret)) {
            log.warn("Invalid webhook secret for user relationship event");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid webhook secret"));
        }

        String type = eventType != null ? eventType : (String) event.get("eventType");
        String blockerId = String.valueOf(event.get("blockerId"));
        String blockedId = String.valueOf(event.get("blockedId"));

        log.info("Received user relationship event: {} from {} to {}", type, blockerId, blockedId);

        try {
            switch (type) {
                case "user.blocked" -> handleUserBlocked(blockerId, blockedId);
                case "user.unblocked" -> handleUserUnblocked(blockerId, blockedId);
                case "user.restricted" -> handleUserRestricted(blockerId, blockedId, event);
                case "user.unrestricted" -> handleUserUnrestricted(blockerId, blockedId);
                default -> log.debug("Ignoring relationship event type: {}", type);
            }

            return ResponseEntity.ok(Map.of("status", "processed"));
        } catch (Exception e) {
            log.error("Error processing relationship event: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Handle user blocked event - create BLOCKS relationship in graph
     */
    private void handleUserBlocked(String blockerId, String blockedId) {
        UserId blockerUserId = UserId.of(blockerId);
        UserId blockedUserId = UserId.of(blockedId);

        // Add BLOCKS relationship
        socialGraphRepository.addEdge(blockerUserId, blockedUserId,
            com.example.socialgraphservice.domain.model.RelationshipType.BLOCKS);

        // Remove any existing FOLLOWS relationship (blocking removes follows)
        socialGraphRepository.removeEdge(blockerUserId, blockedUserId,
            com.example.socialgraphservice.domain.model.RelationshipType.FOLLOWS);
        socialGraphRepository.removeEdge(blockedUserId, blockerUserId,
            com.example.socialgraphservice.domain.model.RelationshipType.FOLLOWS);

        log.info("User {} blocked user {} in social graph", blockerId, blockedId);
    }

    /**
     * Handle user unblocked event - remove BLOCKS relationship from graph
     */
    private void handleUserUnblocked(String blockerId, String blockedId) {
        UserId blockerUserId = UserId.of(blockerId);
        UserId blockedUserId = UserId.of(blockedId);

        socialGraphRepository.removeEdge(blockerUserId, blockedUserId,
            com.example.socialgraphservice.domain.model.RelationshipType.BLOCKS);

        log.info("User {} unblocked user {} in social graph", blockerId, blockedId);
    }

    /**
     * Handle user restricted event - store restriction metadata
     * Note: Restrictions are softer than blocks, user can still follow but interactions limited
     */
    private void handleUserRestricted(String restrictorId, String restrictedId, Map<String, Object> event) {
        // For now, log the restriction - can be extended to store in graph metadata
        String restrictionType = (String) event.getOrDefault("restrictionType", "COMMENT_LIMIT");
        log.info("User {} restricted user {} with type {} - noted in social graph",
            restrictorId, restrictedId, restrictionType);
    }

    /**
     * Handle user unrestricted event
     */
    private void handleUserUnrestricted(String restrictorId, String restrictedId) {
        log.info("User {} unrestricted user {} - noted in social graph", restrictorId, restrictedId);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
