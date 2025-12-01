package com.pm.contentgeneratortesting.client;

import com.pm.contentgeneratortesting.config.ContentGenProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Client for authenticating with auth-service and obtaining JWT tokens
 */
@Component
public class AuthServiceClient {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceClient.class);

    private final RestTemplate restTemplate;
    private final ContentGenProperties props;

    public AuthServiceClient(RestTemplate restTemplate, ContentGenProperties props) {
        this.restTemplate = restTemplate;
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
    String authUrl = buildAuthUrl();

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
            Integer userId = null;

            // Check for userId at root level
            if (body.containsKey("userId")) {
                userId = ((Number) body.get("userId")).intValue();
            }
            // Check for user object with id field
            else if (body.containsKey("user") && body.get("user") instanceof Map) {
                Map<String, Object> userObj = (Map<String, Object>) body.get("user");
                if (userObj.containsKey("id")) {
                    userId = ((Number) userObj.get("id")).intValue();
                }
            }
            // Check for id at root level
            else if (body.containsKey("id")) {
                userId = ((Number) body.get("id")).intValue();
            }

            log.info("Successfully authenticated. Token received: {}...",
                    token.substring(0, Math.min(20, token.length())));
            if (userId != null) {
                log.info("User ID extracted from response: {}", userId);
            } else {
                log.warn("User ID not found in auth response. Will use random creatorId for uploads.");
                log.debug("Response body: {}", body);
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
public record AuthResponse(String token, Integer userId) {}

    private String buildAuthUrl() {
        String baseUrl = props.isUseGateway()
            ? props.getGatewayBaseUrl()
            : props.getAuthServiceUrl();

        if (props.isUseGateway()) {
            return baseUrl.endsWith("/")
                ? baseUrl + "api/v1/auth/login"
                : baseUrl + "/api/v1/auth/login";
        } else {
            return baseUrl.endsWith("/")
                ? baseUrl + "v1/auth/login"
                : baseUrl + "/v1/auth/login";
        }
    }
}

