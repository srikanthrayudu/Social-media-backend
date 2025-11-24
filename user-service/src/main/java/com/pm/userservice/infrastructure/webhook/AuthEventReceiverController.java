package com.pm.userservice.infrastructure.webhook;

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

/**
 * Webhook receiver for auth events from auth-service
 */
@RestController
@RequestMapping("/internal/auth-events")
public class AuthEventReceiverController {

    private static final Logger log = LoggerFactory.getLogger(AuthEventReceiverController.class);

    private final AuthEventHandler eventHandler;
    private final ObjectMapper objectMapper;
    private final String webhookSecret;

    public AuthEventReceiverController(
            AuthEventHandler eventHandler,
            ObjectMapper objectMapper,
            @Value("${auth.webhook.secret:default-webhook-secret-change-me-in-production}") String webhookSecret) {
        this.eventHandler = eventHandler;
        this.objectMapper = objectMapper;
        this.webhookSecret = webhookSecret;
    }

    /**
     * Receive and process auth events from auth-service
     */
    @PostMapping
    public ResponseEntity<?> handleAuthEvent(
            @RequestHeader("X-Webhook-Signature") String signature,
            @RequestHeader(value = "X-Event-Type", required = false) String eventType,
            @RequestHeader(value = "X-Event-Id", required = false) String eventId,
            @RequestBody AuthEventPayload payload) {

        log.info("📨 Received auth event webhook: {} (ID: {})", eventType, eventId);

        try {
            // Verify webhook signature
            if (!verifySignature(payload, signature)) {
                log.warn("⚠️ Invalid webhook signature for event: {}", eventId);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid signature"));
            }

            // Process the event
            eventHandler.handleAuthEvent(payload);

            log.info("✅ Auth event processed successfully: {}", eventType);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "eventId", eventId,
                    "message", "Event processed"
            ));

        } catch (Exception e) {
            log.error("❌ Failed to process auth event {}: {}", eventType, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", "Failed to process event",
                            "message", e.getMessage()
                    ));
        }
    }

    /**
     * Verify HMAC-SHA256 signature from auth-service
     */
    private boolean verifySignature(AuthEventPayload payload, String receivedSignature) {
        try {
            String payloadJson = objectMapper.writeValueAsString(payload);

            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );
            mac.init(secretKeySpec);

            byte[] hash = mac.doFinal(payloadJson.getBytes(StandardCharsets.UTF_8));
            String computedSignature = Base64.getEncoder().encodeToString(hash);

            return computedSignature.equals(receivedSignature);

        } catch (Exception e) {
            log.error("Failed to verify webhook signature", e);
            return false;
        }
    }
}

