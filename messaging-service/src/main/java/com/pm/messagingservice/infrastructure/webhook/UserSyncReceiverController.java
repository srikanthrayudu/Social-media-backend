package com.pm.messagingservice.infrastructure.webhook;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Webhook receiver for user sync events from user-service
 */
@RestController
@RequestMapping("/internal/user-sync")
public class UserSyncReceiverController {

    private static final Logger log = LoggerFactory.getLogger(UserSyncReceiverController.class);

    private final Map<String, Map<String, Object>> userCache = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;
    private final String webhookSecret;

    public UserSyncReceiverController(
            ObjectMapper objectMapper,
            @Value("${user.sync.webhook.secret:default-webhook-secret-change-me}") String webhookSecret) {
        this.objectMapper = objectMapper;
        this.webhookSecret = webhookSecret;
    }

    @PostMapping
    public ResponseEntity<?> handleUserSyncEvent(
            @RequestHeader("X-Webhook-Signature") String signature,
            @RequestHeader(value = "X-Event-Type", required = false) String eventType,
            @RequestHeader(value = "X-Event-Id", required = false) String eventId,
            @RequestBody UserSyncEventPayload payload) {

        log.info("📨 Received user sync event: {} for user: {}", eventType, payload.getUserId());

        try {
            if (!verifySignature(payload, signature)) {
                log.warn("⚠️ Invalid webhook signature");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid signature"));
            }

            handleEvent(payload);

            return ResponseEntity.ok(Map.of("status", "success"));

        } catch (Exception e) {
            log.error("❌ Failed to process user sync event: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    private void handleEvent(UserSyncEventPayload event) {
        String userId = event.getUserId();

        switch (event.getEventType()) {
            case USER_CREATED:
            case USER_UPDATED:
            case USER_AVATAR_UPDATED:
                userCache.put(userId, event.getUserData());
                log.info("✅ User {} cached", userId);
                break;
            case USER_ACTIVATED:
                if (userCache.containsKey(userId)) {
                    userCache.get(userId).put("active", true);
                }
                break;
            case USER_DEACTIVATED:
                if (userCache.containsKey(userId)) {
                    userCache.get(userId).put("active", false);
                }
                break;
        }
    }

    private boolean verifySignature(UserSyncEventPayload payload, String receivedSignature) {
        try {
            String payloadJson = objectMapper.writeValueAsString(payload);
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(payloadJson.getBytes(StandardCharsets.UTF_8));
            String computedSignature = Base64.getEncoder().encodeToString(hash);
            return computedSignature.equals(receivedSignature);
        } catch (Exception e) {
            log.error("Failed to verify signature", e);
            return false;
        }
    }

    public boolean isUserCached(String userId) {
        return userCache.containsKey(userId);
    }

    public Map<String, Object> getCachedUser(String userId) {
        return userCache.get(userId);
    }
}

