package com.pm.authservice.infrastructure.webhook;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * Declarative HTTP client for sending auth events to other services.
 * Modern replacement for direct RestClient calls.
 */
@HttpExchange
public interface AuthEventWebhookHttpClient {

    /**
     * Send auth event to a service endpoint.
     */
    @PostExchange
    void sendAuthEvent(
            @RequestHeader("X-Webhook-Signature") String signature,
            @RequestHeader("X-Event-Type") String eventType,
            @RequestHeader("X-Event-Id") String eventId,
            @RequestBody AuthEventPayload event
    );
}

