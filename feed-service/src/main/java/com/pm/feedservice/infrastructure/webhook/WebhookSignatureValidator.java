package com.pm.feedservice.infrastructure.webhook;

import com.pm.feedservice.infrastructure.config.FeedServiceProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Validates webhook signatures to ensure requests come from trusted sources.
 */
@Component
public class WebhookSignatureValidator {
    private static final Logger log = LoggerFactory.getLogger(WebhookSignatureValidator.class);
    private static final String SIGNATURE_ALGORITHM = "HmacSHA256";

    private final String webhookSecret;
    private final boolean validationEnabled;

    public WebhookSignatureValidator(FeedServiceProperties properties) {
        this.webhookSecret = properties.webhook().secret();
        this.validationEnabled = properties.webhook().validationEnabled();
    }

    /**
     * Validate webhook signature.
     *
     * @param signature The signature from X-Webhook-Signature header
     * @param eventId The event ID from X-Webhook-ID header
     * @param timestamp The timestamp from X-Webhook-Timestamp header
     * @param eventType The event type from X-Webhook-Event header
     * @return true if signature is valid or validation is disabled
     */
    public boolean validateSignature(String signature, String eventId, String timestamp, String eventType) {
        if (!validationEnabled) {
            log.debug("Webhook signature validation disabled");
            return true;
        }

        if (signature == null || eventId == null || timestamp == null || eventType == null) {
            log.warn("Missing required webhook headers for signature validation");
            return false;
        }

        try {
            String expectedSignature = generateSignature(eventId, timestamp, eventType);
            boolean valid = signature.equals(expectedSignature);

            if (!valid) {
                log.warn("Invalid webhook signature: eventId={}, eventType={}", eventId, eventType);
            }

            return valid;

        } catch (Exception e) {
            log.error("Error validating webhook signature: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Generate expected signature for comparison.
     */
    private String generateSignature(String eventId, String timestamp, String eventType)
            throws NoSuchAlgorithmException, InvalidKeyException {
        String payload = eventId + "." + timestamp + "." + eventType;

        Mac mac = Mac.getInstance(SIGNATURE_ALGORITHM);
        SecretKeySpec secretKeySpec = new SecretKeySpec(
            webhookSecret.getBytes(StandardCharsets.UTF_8),
            SIGNATURE_ALGORITHM
        );
        mac.init(secretKeySpec);

        byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(hash);
    }
}
