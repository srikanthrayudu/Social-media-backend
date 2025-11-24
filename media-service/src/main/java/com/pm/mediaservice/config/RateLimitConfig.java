package com.pm.mediaservice.config;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Rate Limiting Configuration
 * Protects the service from abuse and ensures fair usage
 */
@Configuration
public class RateLimitConfig {

    @Bean
    public RateLimiterRegistry rateLimiterRegistry() {
        RateLimiterConfig config = RateLimiterConfig.custom()
                .limitRefreshPeriod(Duration.ofMinutes(1))
                .limitForPeriod(10) // 10 uploads per minute per user
                .timeoutDuration(Duration.ofSeconds(5))
                .build();

        return RateLimiterRegistry.of(config);
    }

    @Bean
    public RateLimiter uploadRateLimiter(RateLimiterRegistry registry) {
        return registry.rateLimiter("uploadRateLimiter");
    }

    @Bean
    public RateLimiter interactionRateLimiter(RateLimiterRegistry registry) {
        RateLimiterConfig interactionConfig = RateLimiterConfig.custom()
                .limitRefreshPeriod(Duration.ofMinutes(1))
                .limitForPeriod(100) // 100 interactions per minute per user
                .timeoutDuration(Duration.ofSeconds(1))
                .build();

        return registry.rateLimiter("interactionRateLimiter", interactionConfig);
    }
}

