package com.pm.apigateway.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Filter to allow testing tools (like content-generator-testing) to bypass JWT authentication
 * using a simple API key. This should ONLY be enabled in development/testing environments.
 */
public class TestingApiKeyFilter extends OncePerRequestFilter {

    private final String validApiKey;

    public TestingApiKeyFilter(String validApiKey) {
        this.validApiKey = validApiKey;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Check for X-API-Key header
        String apiKey = request.getHeader("X-API-Key");

        if (StringUtils.hasText(apiKey) && apiKey.equals(validApiKey)) {
            // Valid API key - authenticate as testing user
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                "testing-user", null, Collections.emptyList()
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}

