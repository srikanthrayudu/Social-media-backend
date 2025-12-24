package com.pm.contentviewertesting.client;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.Map;

/**
 * Declarative HTTP client for auth-service using Spring's @HttpExchange.
 * Modern replacement for direct RestClient calls.
 */
@HttpExchange
public interface AuthServiceHttpClient {

    /**
     * Login via gateway and get JWT token.
     */
    @PostExchange(value = "/api/v1/auth/login", contentType = MediaType.APPLICATION_JSON_VALUE)
    Map<String, Object> loginViaGateway(@RequestBody Map<String, String> loginRequest);

    /**
     * Login via direct service and get JWT token.
     */
    @PostExchange(value = "/v1/auth/login", contentType = MediaType.APPLICATION_JSON_VALUE)
    Map<String, Object> loginDirect(@RequestBody Map<String, String> loginRequest);
}

