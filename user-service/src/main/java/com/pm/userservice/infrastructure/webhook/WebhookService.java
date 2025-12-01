package com.pm.userservice.infrastructure.webhook;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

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
public class WebhookService {
    private static final Logger log = LoggerFactory.getLogger(WebhookService.class);
    private static final int MAX_RETRIES = 3;
    private static final String SIGNATURE_ALGORITHM = "HmacSHA256";

    private final RestTemplate restTemplate;

    @Value("${feed.service.url:http://feed-service:8083}")
    private String feedServiceUrl;

    @Value("${messaging.service.url:http://messaging-service:8084}")
    private String messagingServiceUrl;

    @Value("${webhook.secret:default-webhook-secret-change-in-production}")
    private String webhookSecret;

    @Value("${webhook.enabled:true}")
    private boolean webhookEnabled;

    public WebhookService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Send a webhook event asynchronously to feed-service with retries.
     */
    @Async("webhookExecutor")
    public void sendToFeedService(WebhookEvent event) {
        if (!webhookEnabled) {
            log.debug("Webhooks disabled, skipping event: {}", event.getEventType());
            return;
        }

        String url = determineWebhookUrl(event);
        if (url == null) {
            log.warn("No webhook URL configured for event type: {}", event.getEventType());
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
            log.debug("Webhooks disabled, skipping event: {}", event.getEventType());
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
     * Send webhook with exponential backoff retry logic.
     */
    private void sendWithRetry(String url, WebhookEvent event, int attemptNumber) {
        try {
            HttpHeaders headers = createHeaders(event);
            Map<String, Object> body = createRequestBody(event);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Void> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                request,
                Void.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Webhook delivered successfully: event={}, url={}, attempt={}",
                    event.getEventType(), url, attemptNumber + 1);
            } else {
                log.warn("Webhook returned non-2xx status: event={}, status={}, attempt={}",
                    event.getEventType(), response.getStatusCode(), attemptNumber + 1);
                retryIfPossible(url, event, attemptNumber);
            }

        } catch (RestClientException e) {
            log.error("Webhook delivery failed: event={}, url={}, attempt={}, error={}",
                event.getEventType(), url, attemptNumber + 1, e.getMessage());
            retryIfPossible(url, event, attemptNumber);
        } catch (Exception e) {
            log.error("Unexpected error sending webhook: event={}, error={}",
                event.getEventType(), e.getMessage(), e);
        }
    }

    /**
     * Retry with exponential backoff if max retries not reached.
     */
    private void retryIfPossible(String url, WebhookEvent event, int attemptNumber) {
        if (attemptNumber < MAX_RETRIES - 1) {
            long delayMs = (long) Math.pow(2, attemptNumber) * 1000; // 1s, 2s, 4s
            log.info("Retrying webhook in {}ms: event={}, attempt={}/{}",
                delayMs, event.getEventType(), attemptNumber + 2, MAX_RETRIES);

            try {
                Thread.sleep(delayMs);
                sendWithRetry(url, event, attemptNumber + 1);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                log.warn("Webhook retry interrupted: event={}", event.getEventType());
            }
        } else {
            log.error("Webhook delivery failed after {} attempts: event={}, url={}",
                MAX_RETRIES, event.getEventType(), url);
        }
    }

    /**
     * Create HTTP headers including webhook signature for security.
     */
    private HttpHeaders createHeaders(WebhookEvent event) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Webhook-Event", event.getEventType());
        headers.set("X-Webhook-Source", event.getSource());
        headers.set("X-Webhook-ID", event.getId());
        headers.set("X-Webhook-Timestamp", event.getTimestamp().toString());

        // Add signature for security
        String signature = generateSignature(event);
        if (signature != null) {
            headers.set("X-Webhook-Signature", signature);
        }

        return headers;
    }

    /**
     * Create request body from webhook event.
     */
    private Map<String, Object> createRequestBody(WebhookEvent event) {
        Map<String, Object> body = new HashMap<>(event.getPayload());
        body.put("eventId", event.getId());
        body.put("eventType", event.getEventType());
        body.put("timestamp", event.getTimestamp().toString());
        return body;
    }

    /**
     * Determine the webhook URL based on event type.
     */
    private String determineWebhookUrl(WebhookEvent event) {
        String eventType = event.getEventType();

        if (eventType.equals(WebhookEventType.CATEGORY_WEIGHTS_UPDATED.getValue()) ||
            eventType.equals(WebhookEventType.USER_PREFERENCES_UPDATED.getValue())) {
            return feedServiceUrl + "/users/" + event.getUserId() + "/categories";
        }

        if (eventType.equals(WebhookEventType.USER_PROFILE_UPDATED.getValue())) {
            return feedServiceUrl + "/users/" + event.getUserId() + "/profile";
        }

        if (eventType.equals(WebhookEventType.USER_DELETED.getValue())) {
            return feedServiceUrl + "/users/" + event.getUserId() + "/deleted";
        }

        return null;
    }

    private String determineMessagingWebhookUrl(WebhookEvent event) {
        String eventType = event.getEventType();

        if (eventType.equals(WebhookEventType.USER_CREATED.getValue())) {
            return messagingServiceUrl + "/api/v1/internal/users/sync";
        }

        if (eventType.equals(WebhookEventType.USER_PROFILE_UPDATED.getValue())) {
            return messagingServiceUrl + "/api/v1/internal/users/sync";
        }

        return null;
    }

    /**
     * Generate HMAC signature for webhook security.
     */
    private String generateSignature(WebhookEvent event) {
        try {
            String payload = event.getId() + "." + event.getTimestamp().toString() + "." + event.getEventType();

            Mac mac = Mac.getInstance(SIGNATURE_ALGORITHM);
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                webhookSecret.getBytes(StandardCharsets.UTF_8),
                SIGNATURE_ALGORITHM
            );
            mac.init(secretKeySpec);

            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);

        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            log.error("Failed to generate webhook signature: {}", e.getMessage());
            return null;
        }
    }
}

