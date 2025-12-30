package com.pm.contentviewertesting.client;

import com.pm.contentviewertesting.config.ViewerProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Client for authenticating with auth-service and obtaining JWT tokens.
 * Uses Spring HTTP Interface (AuthServiceHttpClient) instead of direct RestClient calls.
 */
@Component
public class AuthServiceClient {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceClient.class);

    private final AuthServiceHttpClient httpClient;
    private final String defaultUsername;
    private final String defaultPassword;

    private String cachedToken;
    private Long cachedUserId;
    private long tokenExpiry = 0;

    public AuthServiceClient(AuthServiceHttpClient httpClient, ViewerProperties properties) {
        this.httpClient = httpClient;
        this.defaultUsername = properties.authUsername();
        this.defaultPassword = properties.authPassword();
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
        try {
            Map<String, String> loginRequest = Map.of(
                    "identifier", username,
                    "password", password);

            log.info("Authenticating with auth-service");

            Map<String, Object> body = httpClient.loginViaGateway(loginRequest);

            if (body != null && body.containsKey("token")) {
                String token = (String) body.get("token");

                // Try to extract user ID from multiple possible locations
                Long userId = null;

                if (body.containsKey("userId")) {
                    userId = ((Number) body.get("userId")).longValue();
                } else if (body.get("user") instanceof Map<?, ?> userObj) {
                    if (userObj.get("id") instanceof Number id) {
                        userId = id.longValue();
                    }
                } else if (body.get("id") instanceof Number id) {
                    userId = id.longValue();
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
    public record AuthResponse(String token, Long userId, String username) {
    }
}
