package com.pm.apigateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Configuration properties for API Gateway.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 */
@ConfigurationProperties(prefix = "gateway")
public record GatewayProperties(
        JwtConfig jwt,
        RateLimitConfig rateLimit,
        ServicesConfig services,
        SecurityConfig security,
        CorsConfig cors,
        RedisConfig redis
) {
    /**
     * JWT token configuration.
     */
    public record JwtConfig(
            String secret,
            List<String> publicPaths
    ) {
        public JwtConfig {
            if (secret == null || secret.isBlank()) {
                throw new IllegalArgumentException("JWT secret cannot be blank");
            }
            if (publicPaths == null) {
                publicPaths = List.of();
            }
        }
    }

    /**
     * Rate limiting configuration.
     */
    public record RateLimitConfig(
            int requestsPerSecond,
            int burstCapacity,
            int perMinute,
            RedisRateLimitConfig redis,
            Map<String, Integer> endpointLimits
    ) {
        public RateLimitConfig {
            if (requestsPerSecond <= 0) {
                requestsPerSecond = 10;
            }
            if (burstCapacity <= 0) {
                burstCapacity = 20;
            }
            if (perMinute <= 0) {
                perMinute = 120;
            }
            if (redis == null) {
                redis = new RedisRateLimitConfig(true, "gateway:ratelimit:");
            }
            if (endpointLimits == null) {
                endpointLimits = Map.of(
                        "/api/v1/media/upload", 10,
                        "/api/v1/media", 30,
                        "/api/v1/feed", 60,
                        "/api/v1/conversations", 100,
                        "/api/v1/messages", 150,
                        "/api/auth", 30
                );
            }
        }

        public record RedisRateLimitConfig(
                boolean enabled,
                String keyPrefix
        ) {
            public RedisRateLimitConfig {
                if (keyPrefix == null || keyPrefix.isBlank()) {
                    keyPrefix = "gateway:ratelimit:";
                }
            }
        }
    }

    /**
     * Backend services configuration.
     */
    public record ServicesConfig(
            String authServiceUrl,
            String userServiceUrl,
            String mediaServiceUrl,
            String feedServiceUrl,
            String messagingServiceUrl,
            String socialGraphServiceUrl,
            String commentServiceUrl
    ) {
        public ServicesConfig {
            if (authServiceUrl == null) authServiceUrl = "http://auth-service:8080";
            if (userServiceUrl == null) userServiceUrl = "http://user-service:8081";
            if (mediaServiceUrl == null) mediaServiceUrl = "http://media-service:8082";
            if (feedServiceUrl == null) feedServiceUrl = "http://feed-service:8083";
            if (messagingServiceUrl == null) messagingServiceUrl = "http://messaging-service:8084";
            if (socialGraphServiceUrl == null) socialGraphServiceUrl = "http://social-graph-service:8085";
            if (commentServiceUrl == null) commentServiceUrl = "http://comment-service:8086";
        }
    }

    /**
     * Security configuration including testing mode.
     */
    public record SecurityConfig(
            TestingConfig testing
    ) {
        public SecurityConfig {
            if (testing == null) {
                testing = new TestingConfig(false, "");
            }
        }

        public record TestingConfig(
                boolean enabled,
                String apiKey
        ) {
            public TestingConfig {
                if (apiKey == null) {
                    apiKey = "";
                }
            }
        }
    }

    /**
     * CORS configuration.
     */
    public record CorsConfig(
            List<String> allowedOrigins,
            List<String> allowedMethods,
            List<String> allowedHeaders,
            List<String> exposedHeaders,
            boolean allowCredentials,
            Duration maxAge
    ) {
        public CorsConfig {
            if (allowedOrigins == null || allowedOrigins.isEmpty()) {
                allowedOrigins = List.of("http://localhost:3000", "http://localhost:5173");
            }
            if (allowedMethods == null || allowedMethods.isEmpty()) {
                allowedMethods = List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS");
            }
            if (allowedHeaders == null || allowedHeaders.isEmpty()) {
                allowedHeaders = List.of("Authorization", "Content-Type", "Accept", "X-Correlation-ID", "X-Request-ID", "X-API-Key");
            }
            if (exposedHeaders == null || exposedHeaders.isEmpty()) {
                exposedHeaders = List.of("X-Correlation-ID", "X-Request-ID", "X-Rate-Limit-Limit", "X-Rate-Limit-Remaining", "X-Rate-Limit-Reset");
            }
            if (maxAge == null) {
                maxAge = Duration.ofHours(1);
            }
        }
    }

    /**
     * Redis configuration.
     */
    public record RedisConfig(
            String host,
            int port
    ) {
        public RedisConfig {
            if (host == null || host.isBlank()) {
                host = "localhost";
            }
            if (port <= 0) {
                port = 6379;
            }
        }
    }

    // Provide defaults for null nested records
    public GatewayProperties {
        if (security == null) {
            security = new SecurityConfig(null);
        }
        if (cors == null) {
            cors = new CorsConfig(null, null, null, null, true, null);
        }
        if (redis == null) {
            redis = new RedisConfig(null, 0);
        }
        if (rateLimit == null) {
            rateLimit = new RateLimitConfig(0, 0, 0, null, null);
        }
    }
}
