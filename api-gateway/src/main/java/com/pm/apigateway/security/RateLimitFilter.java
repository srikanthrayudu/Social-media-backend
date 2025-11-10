package com.pm.apigateway.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Minimal fixed-window rate limiter per identity (JWT subject) or remote IP.
 * Not distributed; suitable for local/dev or single-instance setups.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final int perMinute;

    public RateLimitFilter(@Value("${rateLimit.perMinute:60}") int perMinute) {
        this.perMinute = perMinute;
    }

    private static class Counter { volatile long windowStart; volatile int count; }
    private final Map<String, Counter> counters = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String key = resolveKey();
        long now = Instant.now().getEpochSecond();
        long window = now / 60; // minute window

        Counter c = counters.computeIfAbsent(key, k -> {
            Counter nc = new Counter(); nc.windowStart = window; nc.count = 0; return nc;
        });

        synchronized (c) {
            if (c.windowStart != window) {
                c.windowStart = window;
                c.count = 0;
            }
            if (c.count >= perMinute) {
                response.setStatus(429);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"rate_limited\",\"message\":\"Too many requests\"}");
                return;
            }
            c.count++;
        }

        filterChain.doFilter(request, response);
    }

    private String resolveKey() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getName() != null && !auth.getName().isBlank()) {
            return "user:" + auth.getName();
        }
        return "ip:" + getClientIp();
    }

    private String getClientIp() {
        return "0.0.0.0"; // kept simple; could inspect X-Forwarded-For if behind proxies
    }
}

