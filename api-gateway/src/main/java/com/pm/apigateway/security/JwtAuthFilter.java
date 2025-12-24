package com.pm.apigateway.security;

import com.pm.apigateway.config.GatewayProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final SecretKey key;

    public JwtAuthFilter(GatewayProperties gatewayProperties) {
        this.key = Keys.hmacShaKeyFor(gatewayProperties.jwt().secret().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String auth = request.getHeader("Authorization");
        if (StringUtils.hasText(auth) && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);
            try {
                Jws<Claims> jws = Jwts.parser()
                        .verifyWith(key)
                        .build()
                        .parseSignedClaims(token);
                Claims claims = jws.getPayload();

                String subject = claims.getSubject();
                if (StringUtils.hasText(subject)) {
                    Authentication authentication = new UsernamePasswordAuthenticationToken(subject, null,
                            Collections.emptyList());
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }

                final String userIdHeader = resolveUserIdForHeader(claims);
                if (StringUtils.hasText(userIdHeader)) {
                    HttpServletRequest wrapped = new HttpServletRequestWrapper(request) {
                        @Override
                        public String getHeader(String name) {
                            if ("X-User-Id".equalsIgnoreCase(name)) {
                                return userIdHeader;
                            }
                            return super.getHeader(name);
                        }

                        @Override
                        public java.util.Enumeration<String> getHeaders(String name) {
                            if ("X-User-Id".equalsIgnoreCase(name)) {
                                return java.util.Collections.enumeration(java.util.List.of(userIdHeader));
                            }
                            return super.getHeaders(name);
                        }

                        @Override
                        public java.util.Enumeration<String> getHeaderNames() {
                            java.util.List<String> names = java.util.Collections.list(super.getHeaderNames());
                            boolean present = names.stream().anyMatch(n -> "X-User-Id".equalsIgnoreCase(n));
                            if (!present)
                                names.add("X-User-Id");
                            return java.util.Collections.enumeration(names);
                        }
                    };
                    filterChain.doFilter(wrapped, response);
                    return;
                }

            } catch (JwtException e) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }

    private String resolveUserIdForHeader(Claims claims) {
        Object userId = claims.get("userId");
        if (userId == null)
            userId = claims.get("uid");
        if (userId == null)
            userId = claims.get("id");

        if (userId != null) {
            String s = String.valueOf(userId).trim();
            if (!s.isEmpty())
                return s;
        }

        String subject = claims.getSubject();
        return (subject == null) ? null : subject.trim();
    }
}
