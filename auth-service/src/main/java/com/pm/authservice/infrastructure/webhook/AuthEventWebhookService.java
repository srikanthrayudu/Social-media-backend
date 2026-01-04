package com.pm.authservice.infrastructure.webhook;

import com.pm.authservice.config.AuthProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.observation.annotation.Observed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Service for sending auth events to other microservices via webhooks
 */
@Service
@Observed(name = "auth.webhook.service")
public class AuthEventWebhookService {

    private static final Logger log = LoggerFactory.getLogger(AuthEventWebhookService.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final AuthProperties authProperties;
    private final List<String> targetServices;

    public AuthEventWebhookService(
            RestClient restClient,
            ObjectMapper objectMapper,
            AuthProperties authProperties) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
        this.authProperties = authProperties;
        this.targetServices = parseTargetServices(authProperties.webhook().targetServices());
    }

    private List<String> parseTargetServices(String servicesStr) {
        if (servicesStr == null || servicesStr.isBlank()) {
            // Default services
            return Arrays.asList(
                    "http://user-service:8081/api/v1/internal/auth-events",
                    "http://media-service:8082/api/v1/internal/auth-events",
                    "http://feed-service:8083/api/v1/internal/auth-events",
                    "http://messaging-service:8087/api/v1/internal/auth-events");
        }
        return Arrays.asList(servicesStr.split(","));
    }

    /**
     * Send auth event to all registered services asynchronously
     */
    @Async
    public void sendAuthEvent(AuthEventPayload event) {
        log.info("🔔 Broadcasting auth event: {} for user: {}", event.eventType(), event.userId());

        for (String serviceUrl : targetServices) {
            try {
                sendToService(serviceUrl, event);
            } catch (Exception e) {
                log.error("❌ Failed to send auth event to {}: {}", serviceUrl, e.getMessage());
                // Don't throw - continue sending to other services
            }
        }
    }

    /**
     * Send event to a specific service with retry logic
     */
    private void sendToService(String serviceUrl, AuthEventPayload event) {
        int maxRetries = 3;
        int retryDelay = 1000; // 1 second

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                String signature = generateSignature(event);

                restClient.post()
                        .uri(serviceUrl)
                        .header("X-Webhook-Signature", signature)
                        .header("X-Event-Type", event.eventType().name())
                        .header("X-Event-Id", event.eventId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(event)
                        .retrieve()
                        .toBodilessEntity();

                log.info("✅ Auth event sent to {} (attempt {}): {}",
                        serviceUrl, attempt, event.eventType());
                return; // Success

            } catch (Exception e) {
                log.warn("⚠️ Failed to send to {} (attempt {}/{}): {}",
                        serviceUrl, attempt, maxRetries, e.getMessage());

                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(retryDelay * attempt); // Exponential backoff
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                } else {
                    log.error("❌ All retry attempts failed for {}", serviceUrl);
                }
            }
        }
    }

    /**
     * Generate HMAC-SHA256 signature for webhook verification
     */
    private String generateSignature(AuthEventPayload event) {
        try {
            String payload = objectMapper.writeValueAsString(event);

            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    authProperties.webhook().secret().getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256");
            mac.init(secretKeySpec);

            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            log.error("Failed to generate webhook signature", e);
            throw new RuntimeException("Failed to generate webhook signature", e);
        }
    }

    /**
     * Convenience methods for common events
     */
    public void sendUserDeletedEvent(String userId) {
        AuthEventPayload event = new AuthEventPayload(
                UUID.randomUUID().toString(),
                AuthEventType.USER_DELETED,
                userId,
                java.time.Instant.now(),
                Map.of("reason", "User requested account deletion"));
        sendAuthEvent(event);
    }

    public void sendPasswordChangedEvent(String userId) {
        AuthEventPayload event = new AuthEventPayload(
                UUID.randomUUID().toString(),
                AuthEventType.PASSWORD_CHANGED,
                userId,
                java.time.Instant.now(),
                Collections.emptyMap());
        sendAuthEvent(event);
    }

    public void sendAccountLockedEvent(String userId, String reason) {
        AuthEventPayload event = new AuthEventPayload(
                UUID.randomUUID().toString(),
                AuthEventType.ACCOUNT_LOCKED,
                userId,
                java.time.Instant.now(),
                Map.of("reason", reason));
        sendAuthEvent(event);
    }

    public void sendAccountDisabledEvent(String userId, String reason) {
        AuthEventPayload event = new AuthEventPayload(
                UUID.randomUUID().toString(),
                AuthEventType.ACCOUNT_DISABLED,
                userId,
                java.time.Instant.now(),
                Map.of("reason", reason));
        sendAuthEvent(event);
    }

    public void sendSessionTerminatedEvent(String userId) {
        AuthEventPayload event = new AuthEventPayload(
                UUID.randomUUID().toString(),
                AuthEventType.SESSION_TERMINATED,
                userId,
                java.time.Instant.now(),
                Collections.emptyMap());
        sendAuthEvent(event);
    }

    public void sendUserRegisteredEvent(String userId, String username, String email, String name) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("username", username);
        metadata.put("email", email);
        metadata.put("name", name);

        AuthEventPayload event = new AuthEventPayload(
                UUID.randomUUID().toString(),
                AuthEventType.USER_REGISTERED,
                userId,
                java.time.Instant.now(),
                metadata);
        sendAuthEvent(event);
    }
}
