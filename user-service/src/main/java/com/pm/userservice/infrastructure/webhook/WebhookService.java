package com.pm.userservice.infrastructure.webhook;

import com.pm.userservice.config.UserServiceProperties;
import io.micrometer.observation.annotation.Observed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for sending webhook notifications to external services.
 * Handles async delivery, retries, and signature generation.
 */
@Service
@Observed(name = "webhook.service")
public class WebhookService {
    private static final Logger log = LoggerFactory.getLogger(WebhookService.class);
    private static final int MAX_RETRIES = 3;
    private static final String SIGNATURE_ALGORITHM = "HmacSHA256";

    private final RestClient restClient;
    private final String feedServiceUrl;
    private final String messagingServiceUrl;
    private final String socialGraphServiceUrl;
    private final String webhookSecret;
    private final boolean webhookEnabled;

    public WebhookService(RestClient restClient, UserServiceProperties properties) {
        this.restClient = restClient;
        this.feedServiceUrl = properties.services().feedServiceUrl();
        this.messagingServiceUrl = properties.services().messagingServiceUrl();
        this.socialGraphServiceUrl = properties.services().socialGraphServiceUrl();
        this.webhookSecret = properties.webhook().secret();
        this.webhookEnabled = properties.webhook().enabled();
    }

    /**
     * Send a webhook event asynchronously to feed-service with retries.
     */
    @Async("webhookExecutor")
    public void sendToFeedService(WebhookEvent event) {
        if (!webhookEnabled) {
            log.debug("Webhooks disabled, skipping event: {}", event.eventType());
            return;
        }

        String url = determineWebhookUrl(event);
        if (url == null) {
            log.warn("No webhook URL configured for event type: {}", event.eventType());
            return;
        }

        sendWithRetry(url, event, 0);
    }

    /**
     * Send a webhook event asynchronously to messaging-service with retries.
     */
    @Async("webhookExecutor")
    public void sendToMessagingService(WebhookEvent event) {
        if (!webhookEnabled) {
            log.debug("Webhooks disabled, skipping event: {}", event.eventType());
            return;
        }

        String url = determineMessagingWebhookUrl(event);
        if (url == null) {
            // Not all events need to go to messaging service
            return;
        }

        sendWithRetry(url, event, 0);
    }

    /**
     * Send a webhook event asynchronously to social-graph-service with retries.
     * Used for block/unblock/restrict relationship events.
     */
    @Async("webhookExecutor")
    public void sendToSocialGraphService(WebhookEvent event) {
        if (!webhookEnabled) {
            log.debug("Webhooks disabled, skipping event: {}", event.eventType());
            return;
        }

        String url = determineSocialGraphWebhookUrl(event);
        if (url == null) {
            return;
        }

        sendWithRetry(url, event, 0);
    }

    /**
     * Send webhook with exponential backoff retry logic.
     */
    private void sendWithRetry(String url, WebhookEvent event, int attemptNumber) {
        try {
            Map<String, Object> body = createRequestBody(event);
            String signature = generateSignature(event);

            ResponseEntity<Void> response = restClient.post()
                    .uri(url)
                    .header("X-Webhook-Event", event.eventType())
                    .header("X-Webhook-Source", event.source())
                    .header("X-Webhook-ID", event.id())
                    .header("X-Webhook-Timestamp", event.timestamp().toString())
                    .header("X-Webhook-Signature", signature)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Webhook delivered successfully: event={}, url={}, attempt={}",
                        event.eventType(), url, attemptNumber + 1);
            } else {
                log.warn("Webhook returned non-2xx status: event={}, status={}, attempt={}",
                        event.eventType(), response.getStatusCode(), attemptNumber + 1);
                retryIfPossible(url, event, attemptNumber);
            }

        } catch (Exception e) {
            log.error("Webhook delivery failed: event={}, url={}, attempt={}, error={}",
                    event.eventType(), url, attemptNumber + 1, e.getMessage());
            retryIfPossible(url, event, attemptNumber);
        }
    }

    /**
     * Retry with exponential backoff if max retries not reached.
     */
    private void retryIfPossible(String url, WebhookEvent event, int attemptNumber) {
        if (attemptNumber < MAX_RETRIES - 1) {
            long delayMs = (long) Math.pow(2, attemptNumber) * 1000; // 1s, 2s, 4s
            log.info("Retrying webhook in {}ms: event={}, attempt={}/{}",
                    delayMs, event.eventType(), attemptNumber + 2, MAX_RETRIES);

            try {
                Thread.sleep(delayMs);
                sendWithRetry(url, event, attemptNumber + 1);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                log.warn("Webhook retry interrupted: event={}", event.eventType());
            }
        } else {
            log.error("Webhook delivery failed after {} attempts: event={}, url={}",
                    MAX_RETRIES, event.eventType(), url);
        }
    }

    /**
     * Create request body from webhook event.
     */
    private Map<String, Object> createRequestBody(WebhookEvent event) {
        Map<String, Object> body = new HashMap<>(event.payload());
        body.put("eventId", event.id());
        body.put("eventType", event.eventType());
        body.put("timestamp", event.timestamp().toString());
        return body;
    }

    /**
     * Determine the webhook URL based on event type.
     * Modernized with Java 25 switch expressions.
     */
    private String determineWebhookUrl(WebhookEvent event) {
        String eventType = event.eventType();
        WebhookEventType type = WebhookEventType.fromValue(eventType);

        if (type == null)
            return null;

        return switch (type) {
            case CATEGORY_WEIGHTS_UPDATED, USER_PREFERENCES_UPDATED ->
                feedServiceUrl + "/users/" + event.userId() + "/categories";
            case USER_PROFILE_UPDATED ->
                feedServiceUrl + "/users/" + event.userId() + "/profile";
            case USER_DELETED ->
                feedServiceUrl + "/users/" + event.userId() + "/deleted";
            default -> null;
        };
    }

    /**
     * Modernized with Java 25 switch expressions.
     */
    private String determineMessagingWebhookUrl(WebhookEvent event) {
        String eventType = event.eventType();
        WebhookEventType type = WebhookEventType.fromValue(eventType);

        if (type == null)
            return null;

        return switch (type) {
            case USER_CREATED, USER_PROFILE_UPDATED ->
                messagingServiceUrl + "/api/v1/internal/users/sync";
            default -> null;
        };
    }

    /**
     * Determine the social-graph-service webhook URL based on event type.
     * Handles block/unblock/restrict relationship events.
     */
    private String determineSocialGraphWebhookUrl(WebhookEvent event) {
        String eventType = event.eventType();
        WebhookEventType type = WebhookEventType.fromValue(eventType);

        if (type == null)
            return null;

        return switch (type) {
            case USER_BLOCKED, USER_UNBLOCKED, USER_RESTRICTED, USER_UNRESTRICTED ->
                socialGraphServiceUrl + "/internal/user-relationships";
            case USER_CREATED, USER_DELETED ->
                socialGraphServiceUrl + "/internal/user-sync";
            default -> null;
        };
    }

    /**
     * Generate HMAC signature for webhook security.
     */
    private String generateSignature(WebhookEvent event) {
        try {
            String payload = event.id() + "." + event.timestamp().toString() + "." + event.eventType();

            Mac mac = Mac.getInstance(SIGNATURE_ALGORITHM);
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8),
                    SIGNATURE_ALGORITHM);
            mac.init(secretKeySpec);

            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);

        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            log.error("Failed to generate webhook signature: {}", e.getMessage());
            return null;
        }
    }
}
