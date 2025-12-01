package com.pm.contentviewertesting.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Client for authenticating with auth-service and obtaining JWT tokens.
 * Uses same demo credentials as content-generator-testing.
 */
@Component
public class AuthServiceClient {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceClient.class);

    private final RestTemplate restTemplate;

    @Value("${viewer.gateway-base-url:http://localhost:8080}")
    private String gatewayBaseUrl;

    @Value("${viewer.auth-username:demotest}")
    private String defaultUsername;

    @Value("${viewer.auth-password:Demo@test1}")
    private String defaultPassword;

    private String cachedToken;
    private Long cachedUserId;
    private long tokenExpiry = 0;

    public AuthServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Login with default demo credentials and get JWT token
     */
    public AuthResponse loginWithDefaults() {
        return login(defaultUsername, defaultPassword);
    }

    /**
     * Login to auth-service and get JWT token and userId
     *
     * @param username Username for login
     * @param password Password for login
     * @return AuthResponse with token and userId
     */
    public AuthResponse login(String username, String password) {
        String authUrl = gatewayBaseUrl.endsWith("/")
            ? gatewayBaseUrl + "api/v1/auth/login"
            : gatewayBaseUrl + "/api/v1/auth/login";

        try {
            Map<String, String> loginRequest = Map.of(
                "identifier", username,
                "password", password
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> request = new HttpEntity<>(loginRequest, headers);

            log.info("Authenticating with auth-service: {}", authUrl);
            ResponseEntity<Map> response = restTemplate.postForEntity(authUrl, request, Map.class);

            Map<String, Object> body = response.getBody();
            if (body != null && body.containsKey("token")) {
                String token = (String) body.get("token");

                // Try to extract user ID from multiple possible locations
                Long userId = null;

                if (body.containsKey("userId")) {
                    userId = ((Number) body.get("userId")).longValue();
                } else if (body.containsKey("user") && body.get("user") instanceof Map) {
                    Map<String, Object> userObj = (Map<String, Object>) body.get("user");
                    if (userObj.containsKey("id")) {
                        userId = ((Number) userObj.get("id")).longValue();
                    }
                } else if (body.containsKey("id")) {
                    userId = ((Number) body.get("id")).longValue();
                }

                log.info("Successfully authenticated. Token: {}..., UserId: {}",
                        token.substring(0, Math.min(20, token.length())), userId);

                // Cache the token
                this.cachedToken = token;
                this.cachedUserId = userId;
                this.tokenExpiry = System.currentTimeMillis() + (3600 * 1000); // 1 hour

                return new AuthResponse(token, userId, username);
            } else {
                log.error("Authentication response missing token");
                throw new RuntimeException("Authentication failed: no token in response");
            }
        } catch (Exception e) {
            log.error("Authentication failed: {}", e.getMessage());
            throw new RuntimeException("Failed to authenticate: " + e.getMessage(), e);
        }
    }

    /**
     * Get cached token or login again if expired
     */
    public String getToken() {
        if (cachedToken == null || System.currentTimeMillis() > tokenExpiry) {
            loginWithDefaults();
        }
        return cachedToken;
    }

    /**
     * Get cached user ID
     */
    public Long getUserId() {
        if (cachedUserId == null) {
            loginWithDefaults();
        }
        return cachedUserId;
    }

    /**
     * Check if we have a valid token
     */
    public boolean isAuthenticated() {
        return cachedToken != null && System.currentTimeMillis() < tokenExpiry;
    }

    /**
     * Clear cached authentication
     */
    public void logout() {
        this.cachedToken = null;
        this.cachedUserId = null;
        this.tokenExpiry = 0;
    }

    /**
     * Authentication response containing token, userId, and username
     */
    public record AuthResponse(String token, Long userId, String username) {}
}

