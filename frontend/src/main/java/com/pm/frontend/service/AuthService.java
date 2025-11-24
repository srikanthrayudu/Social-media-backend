package com.pm.frontend.service;

import com.pm.frontend.dto.LoginRequest;
import com.pm.frontend.dto.LoginResponse;
import com.pm.frontend.dto.RegisterRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final WebClient.Builder webClientBuilder;

    @Value("${backend.services.auth-service}")
    private String authServiceUrl;

    public AuthService(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public LoginResponse login(String username, String password) {
        LoginRequest loginRequest = new LoginRequest(username, password);

        try {
            return webClientBuilder.build()
                    .post()
                    .uri(authServiceUrl + "/api/auth/login")
                    .bodyValue(loginRequest)
                    .retrieve()
                    .bodyToMono(LoginResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Login failed: {}", e.getMessage());
            throw new RuntimeException("Login failed: " + e.getMessage());
        }
    }

    public LoginResponse register(RegisterRequest registerRequest) {
        try {
            return webClientBuilder.build()
                    .post()
                    .uri(authServiceUrl + "/api/auth/register")
                    .bodyValue(registerRequest)
                    .retrieve()
                    .bodyToMono(LoginResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("Registration failed: {}", e.getMessage());
            throw new RuntimeException("Registration failed: " + e.getMessage());
        }
    }

    public void logout(String token) {
        try {
            webClientBuilder.build()
                    .post()
                    .uri(authServiceUrl + "/api/auth/logout")
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
        } catch (Exception e) {
            log.error("Logout failed: {}", e.getMessage());
        }
    }
}

