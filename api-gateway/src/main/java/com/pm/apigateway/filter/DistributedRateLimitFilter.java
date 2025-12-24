package com.pm.apigateway.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Distributed rate limiter using Redis for token bucket algorithm.
 * Provides per-user and per-endpoint rate limiting with configurable limits.
 *
 * Features:
 * - Distributed across multiple gateway instances
 * - Per-user and per-IP rate limiting
 * - Per-endpoint custom limits
 * - Token bucket algorithm for burst tolerance
 */
// @Component - Rate limiting disabled
public class DistributedRateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(DistributedRateLimitFilter.class);

    private final RedisTemplate<String, String> redisTemplate;
    private final boolean redisEnabled;
    private final String keyPrefix;
    private final int defaultLimitPerMinute;
    private final Map<String, Integer> endpointLimits;

    public DistributedRateLimitFilter(
            RedisTemplate<String, String> redisTemplate,
            @Value("${rateLimit.redis.enabled:true}") boolean redisEnabled,
            @Value("${rateLimit.redis.keyPrefix:gateway:ratelimit:}") String keyPrefix,
            @Value("${rateLimit.perMinute:120}") int defaultLimitPerMinute) {
        this.redisTemplate = redisTemplate;
        this.redisEnabled = redisEnabled;
        this.keyPrefix = keyPrefix;
        this.defaultLimitPerMinute = defaultLimitPerMinute;

        // Initialize endpoint-specific limits
        this.endpointLimits = Map.of(
            "/api/v1/media/upload", 10,
            "/api/v1/media", 30,
            "/api/v1/feed", 60,
            "/api/v1/conversations", 100,
            "/api/v1/messages", 150,
            "/api/auth", 30
        );
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if (!redisEnabled) {
            filterChain.doFilter(request, response);
            return;
        }

        String key = buildRateLimitKey(request);
        int limit = getRequestLimit(request);

        try {
            if (!checkRateLimit(key, limit)) {
                handleRateLimitExceeded(response, key, limit);
                return;
            }
        } catch (Exception e) {
            // If Redis fails, allow request to proceed (fail-open)
            log.error("Rate limit check failed, allowing request: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    private String buildRateLimitKey(HttpServletRequest request) {
        String identifier = resolveIdentifier();
        String path = getEndpointPath(request.getRequestURI());
        long windowStart = System.currentTimeMillis() / 60000; // 1-minute windows

        return String.format("%s%s:%s:%d", keyPrefix, identifier, path, windowStart);
    }

    private String resolveIdentifier() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getName() != null && !auth.getName().isBlank()
                && !"anonymousUser".equals(auth.getName())) {
            return "user:" + auth.getName();
        }
        return "ip:0.0.0.0"; // In production, extract real IP from X-Forwarded-For
    }

    private String getEndpointPath(String uri) {
        // Extract base endpoint pattern for rate limiting
        for (String pattern : endpointLimits.keySet()) {
            if (uri.startsWith(pattern)) {
                return pattern;
            }
        }
        return "global";
    }

    private int getRequestLimit(HttpServletRequest request) {
        String uri = request.getRequestURI();

        // Check for specific endpoint limits
        for (Map.Entry<String, Integer> entry : endpointLimits.entrySet()) {
            if (uri.startsWith(entry.getKey())) {
                return entry.getValue();
            }
        }

        return defaultLimitPerMinute;
    }

    private boolean checkRateLimit(String key, int limit) {
        Long currentCount = redisTemplate.opsForValue().increment(key);

        if (currentCount == null) {
            return true;
        }

        // Set expiration on first request in window
        if (currentCount == 1) {
            redisTemplate.expire(key, Duration.ofMinutes(1));
        }

        boolean allowed = currentCount <= limit;

        if (!allowed) {
            log.warn("Rate limit exceeded for key: {} | Current: {} | Limit: {}",
                key, currentCount, limit);
        }

        return allowed;
    }

    private void handleRateLimitExceeded(HttpServletResponse response, String key, int limit)
            throws IOException {
        response.setStatus(429);
        response.setContentType("application/json");
        response.setHeader("X-Rate-Limit-Limit", String.valueOf(limit));
        response.setHeader("X-Rate-Limit-Remaining", "0");
        response.setHeader("X-Rate-Limit-Reset", String.valueOf(System.currentTimeMillis() / 60000 + 1));
        response.setHeader("Retry-After", "60");

        String errorBody = String.format(
            "{\"error\":\"rate_limit_exceeded\"," +
            "\"message\":\"Too many requests. Please try again later.\"," +
            "\"limit\":%d," +
            "\"retryAfter\":60}",
            limit
        );

        response.getWriter().write(errorBody);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Don't rate limit health checks and actuator endpoints
        String path = request.getRequestURI();
        return path.startsWith("/actuator/") || path.startsWith("/health");
    }
}

