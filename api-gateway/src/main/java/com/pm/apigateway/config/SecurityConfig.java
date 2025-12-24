package com.pm.apigateway.config;

import com.pm.apigateway.filter.DistributedRateLimitFilter;
import com.pm.apigateway.security.JwtAuthFilter;
import com.pm.apigateway.security.TestingApiKeyFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.ArrayList;

/**
 * Centralized security configuration for API Gateway.
 * Uses @EnableMethodSecurity for method-level security support (@PreAuthorize, @PostAuthorize).
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final DistributedRateLimitFilter distributedRateLimitFilter;
    private final GatewayProperties gatewayProperties;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter,
                         DistributedRateLimitFilter distributedRateLimitFilter,
                         GatewayProperties gatewayProperties) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.distributedRateLimitFilter = distributedRateLimitFilter;
        this.gatewayProperties = gatewayProperties;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        GatewayProperties.SecurityConfig.TestingConfig testing = gatewayProperties.security().testing();

        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Always allow CORS preflight
                .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()

                // Public endpoints
                .requestMatchers("/api/auth/**", "/api/webauthn/**").permitAll()
                .requestMatchers("/actuator/**", "/health/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

                // Profiles: public reads
                .requestMatchers("/api/v1/profiles/*").permitAll()
                .requestMatchers("/api/v1/profiles/username/**").permitAll()

                // Profiles: private (requires auth)
                .requestMatchers("/api/v1/profiles/me").authenticated()
                .requestMatchers("/api/v1/profiles/me/**").authenticated()

                // Protected endpoints (versioned API v1 only)
                .requestMatchers("/api/v1/users/**").authenticated()
                .requestMatchers("/api/v1/accounts/**").authenticated()
                .requestMatchers("/api/v1/media/**").authenticated()
                .requestMatchers("/api/v1/feed/**").authenticated()
                .requestMatchers("/api/v1/conversations/**").authenticated()
                .requestMatchers("/api/v1/messages/**").authenticated()
                .requestMatchers("/ws/**").authenticated()

                .anyRequest().permitAll()
            );

        // Add testing API key filter if testing mode is enabled
        if (testing.enabled() && testing.apiKey() != null && !testing.apiKey().isEmpty()) {
            http.addFilterBefore(new TestingApiKeyFilter(testing.apiKey()), UsernamePasswordAuthenticationFilter.class);
        }

        // Add filters in order: JWT Auth → Rate Limiting
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterAfter(distributedRateLimitFilter, JwtAuthFilter.class)
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        GatewayProperties.CorsConfig corsConfig = gatewayProperties.cors();
        CorsConfiguration config = new CorsConfiguration();

        // Use configured origins from configuration properties
        config.setAllowedOrigins(new ArrayList<>(corsConfig.allowedOrigins()));
        config.setAllowedMethods(new ArrayList<>(corsConfig.allowedMethods()));
        config.setAllowedHeaders(new ArrayList<>(corsConfig.allowedHeaders()));
        config.setExposedHeaders(new ArrayList<>(corsConfig.exposedHeaders()));
        config.setAllowCredentials(corsConfig.allowCredentials());
        config.setMaxAge(corsConfig.maxAge().toSeconds());

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
