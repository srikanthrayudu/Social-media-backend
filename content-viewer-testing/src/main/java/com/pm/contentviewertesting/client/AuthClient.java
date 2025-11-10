package com.pm.contentviewertesting.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class AuthClient {

    private static final Logger log = LoggerFactory.getLogger(AuthClient.class);

    private final RestTemplate restTemplate;

    @Value("${viewer.auth-base-url:http://localhost:8080}")
    private String authBaseUrl;

    @Value("${viewer.auth-login-path:/api/auth/login}")
    private String loginPath;

    public AuthClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String login(String identifier, String password) {
        try {
            String url = authBaseUrl + loginPath;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> loginRequest = Map.of(
                "identifier", identifier,
                "password", password
            );

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(loginRequest, headers);
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<Map<String, Object>>() {}
            );

            if (response.getBody() != null && response.getBody().containsKey("token")) {
                String token = (String) response.getBody().get("token");
                log.info("Successfully authenticated user: {}", identifier);
                return token;
            } else {
                log.warn("No token found in login response for user: {}", identifier);
                return null;
            }
        } catch (Exception e) {
            log.error("Failed to authenticate user {}: {}", identifier, e.getMessage());
            return null;
        }
    }
}

