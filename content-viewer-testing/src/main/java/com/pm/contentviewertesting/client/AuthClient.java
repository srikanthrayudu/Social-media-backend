package com.pm.contentviewertesting.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pm.contentviewertesting.config.ViewerProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * Modernized AuthClient using Java 25 HttpClient and ViewerProperties record.
 */
@Component
public class AuthClient {

    private static final Logger log = LoggerFactory.getLogger(AuthClient.class);

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final ViewerProperties props;

    public AuthClient(ObjectMapper objectMapper, ViewerProperties props) {
        this.objectMapper = objectMapper;
        this.props = props;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public String login(String identifier, String password) {
        try {
            // Determine auth URL
            String baseUrl = props.useGateway() ? props.gatewayBaseUrl() : props.baseUrl();
            String loginPath = props.useGateway() ? "/api/auth/login" : "/v1/auth/login";
            String normalizedBase = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
            String url = normalizedBase + loginPath;

            Map<String, String> loginRequest = Map.of(
                    "identifier", identifier,
                    "password", password);

            String requestBody = objectMapper.writeValueAsString(loginRequest);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .timeout(Duration.ofSeconds(10))
                    .build();

            log.info("Authenticating with auth-service (HttpClient): {}", url);

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                Map<String, Object> body = objectMapper.readValue(response.body(),
                        new TypeReference<Map<String, Object>>() {
                        });
                if (body != null && body.containsKey("token")) {
                    String token = (String) body.get("token");
                    log.info("Successfully authenticated user: {}", identifier);
                    return token;
                } else {
                    log.warn("No token found in login response for user: {}", identifier);
                    return null;
                }
            } else {
                log.error("Authentication failed for user {}: Status {}", identifier, response.statusCode());
                return null;
            }
        } catch (Exception e) {
            log.error("Failed to authenticate user {}: {}", identifier, e.getMessage());
            return null;
        }
    }
}
