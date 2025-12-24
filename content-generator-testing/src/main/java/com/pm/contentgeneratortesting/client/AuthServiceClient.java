package com.pm.contentgeneratortesting.client;

import com.pm.contentgeneratortesting.config.ContentGenProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Client for authenticating with auth-service and obtaining JWT tokens.
 * Uses Spring HTTP Interface (AuthServiceHttpInterface) instead of direct RestClient calls.
 */
@Component
public class AuthServiceClient {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceClient.class);

    private final AuthServiceHttpInterface httpClient;
    private final ContentGenProperties props;

    public AuthServiceClient(AuthServiceHttpInterface httpClient, ContentGenProperties props) {
        this.httpClient = httpClient;
        this.props = props;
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

            Map<String, Object> body = props.useGateway()
                    ? httpClient.loginViaGateway(loginRequest)
                    : httpClient.login(loginRequest);

            if (body != null && body.containsKey("token")) {
                String token = (String) body.get("token");

                // Try to extract user ID from multiple possible locations
                Integer userId = null;

                // Check for userId at root level
                if (body.get("userId") instanceof Number n) {
                    userId = n.intValue();
                }
                // Check for user object with id field
                else if (body.get("user") instanceof Map<?, ?> userObj) {
                    if (userObj.get("id") instanceof Number n) {
                        userId = n.intValue();
                    }
                }
                // Check for id at root level
                else if (body.get("id") instanceof Number n) {
                    userId = n.intValue();
                }

                log.info("Successfully authenticated. Token received: {}...",
                        token.substring(0, Math.min(20, token.length())));
                if (userId != null) {
                    log.info("User ID extracted from response: {}", userId);
                } else {
                    log.warn("User ID not found in auth response. Will use random creatorId for uploads.");
                }

                return new AuthResponse(token, userId);
            } else {
                log.error("Authentication response missing token");
                throw new RuntimeException("Authentication failed: no token in response");
            }
        } catch (Exception e) {
            log.error("Authentication failed: {}", e.getMessage());
            throw new RuntimeException("Failed to authenticate with auth-service", e);
        }
    }

    /**
     * Authentication response containing token and userId
     */
    public record AuthResponse(String token, Integer userId) {
    }
}
