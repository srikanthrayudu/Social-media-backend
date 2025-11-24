package com.pm.authservice.infrastructure.webhook;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Service for sending auth events to other microservices via webhooks
 */
@Service
public class AuthEventWebhookService {

    private static final Logger log = LoggerFactory.getLogger(AuthEventWebhookService.class);

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String webhookSecret;
    private final List<String> targetServices;

    public AuthEventWebhookService(
            RestTemplate restTemplate,
            ObjectMapper objectMapper,
            @Value("${auth.webhook.secret:default-webhook-secret-change-me}") String webhookSecret,
            @Value("${auth.webhook.target-services:}") String targetServicesStr) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.webhookSecret = webhookSecret;
        this.targetServices = parseTargetServices(targetServicesStr);
    }

    private List<String> parseTargetServices(String servicesStr) {
        if (servicesStr == null || servicesStr.isBlank()) {
            // Default services
            return Arrays.asList(
                    "http://user-service:8081/internal/auth-events",
                    "http://media-service:8082/internal/auth-events",
                    "http://feed-service:8083/internal/auth-events",
                    "http://messaging-service:8087/internal/auth-events"
            );
        }
        return Arrays.asList(servicesStr.split(","));
    }

    /**
     * Send auth event to all registered services asynchronously
     */
    @Async
    public void sendAuthEvent(AuthEventPayload event) {
        log.info("🔔 Broadcasting auth event: {} for user: {}", event.getEventType(), event.getUserId());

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

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("X-Webhook-Signature", signature);
                headers.set("X-Event-Type", event.getEventType().name());
                headers.set("X-Event-Id", event.getEventId());

                HttpEntity<AuthEventPayload> request = new HttpEntity<>(event, headers);

                restTemplate.postForEntity(serviceUrl, request, Void.class);

                log.info("✅ Auth event sent to {} (attempt {}): {}",
                        serviceUrl, attempt, event.getEventType());
                return; // Success

            } catch (RestClientException e) {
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
                    webhookSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );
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
        AuthEventPayload event = AuthEventPayload.builder()
                .eventType(AuthEventType.USER_DELETED)
                .userId(userId)
                .metadata("reason", "User requested account deletion")
                .build();
        sendAuthEvent(event);
    }

    public void sendPasswordChangedEvent(String userId) {
        AuthEventPayload event = AuthEventPayload.builder()
                .eventType(AuthEventType.PASSWORD_CHANGED)
                .userId(userId)
                .build();
        sendAuthEvent(event);
    }

    public void sendAccountLockedEvent(String userId, String reason) {
        AuthEventPayload event = AuthEventPayload.builder()
                .eventType(AuthEventType.ACCOUNT_LOCKED)
                .userId(userId)
                .metadata("reason", reason)
                .build();
        sendAuthEvent(event);
    }

    public void sendAccountDisabledEvent(String userId, String reason) {
        AuthEventPayload event = AuthEventPayload.builder()
                .eventType(AuthEventType.ACCOUNT_DISABLED)
                .userId(userId)
                .metadata("reason", reason)
                .build();
        sendAuthEvent(event);
    }

    public void sendSessionTerminatedEvent(String userId) {
        AuthEventPayload event = AuthEventPayload.builder()
                .eventType(AuthEventType.SESSION_TERMINATED)
                .userId(userId)
                .build();
        sendAuthEvent(event);
    }

    public void sendUserRegisteredEvent(String userId, String username, String email, String name) {
        AuthEventPayload event = AuthEventPayload.builder()
                .eventType(AuthEventType.USER_REGISTERED)
                .userId(userId)
                .metadata("username", username)
                .metadata("email", email)
                .metadata("name", name)
                .build();
        sendAuthEvent(event);
    }
}

