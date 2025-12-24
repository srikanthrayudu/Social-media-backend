package com.pm.apigateway.config;

// Rate limiting disabled - import commented out
// import com.pm.apigateway.filter.DistributedRateLimitFilter;
import com.pm.apigateway.security.JwtAuthFilter;
import com.pm.apigateway.security.TestingApiKeyFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    // Rate limiting disabled - field commented out
    // private final DistributedRateLimitFilter distributedRateLimitFilter;

    @Value("${security.testing.enabled:false}")
    private boolean testingModeEnabled;

    @Value("${security.testing.api-key:}")
    private String testingApiKey;

    @Value("${cors.allowed-origins:http://localhost:3000,http://localhost:5173}")
    private String allowedOrigins;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter/*, DistributedRateLimitFilter distributedRateLimitFilter*/) {
        this.jwtAuthFilter = jwtAuthFilter;
        // this.distributedRateLimitFilter = distributedRateLimitFilter;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // No requiresChannel() configuration - allows both HTTP and HTTPS without redirects
            .authorizeHttpRequests(auth -> auth
                // Always allow CORS preflight
                .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()

                // Public endpoints - Auth service (both old and new paths for backward compatibility)
                .requestMatchers("/api/auth/**", "/api/webauthn/**").permitAll()
                .requestMatchers("/api/v1/auth/**", "/api/v1/webauthn/**").permitAll()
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
                // Note: /ws/** not included - WebSocket connects directly to messaging-service
                .requestMatchers("/api/v1/comments/**").authenticated()
                .requestMatchers("/api/v1/social/**").authenticated()

                .anyRequest().permitAll()
            );

        // Add testing API key filter if testing mode is enabled
        if (testingModeEnabled && testingApiKey != null && !testingApiKey.isEmpty()) {
            http.addFilterBefore(new TestingApiKeyFilter(testingApiKey), UsernamePasswordAuthenticationFilter.class);
        }

        // Add filters in order: JWT Auth → Rate Limiting
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            // .addFilterAfter(distributedRateLimitFilter, JwtAuthFilter.class)
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Use configured origins from environment or application.yml
        config.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));

        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));

        config.setAllowedHeaders(Arrays.asList(
            "Authorization",
            "Content-Type",
            "Accept",
            "X-Correlation-ID",
            "X-Request-ID",
            "X-API-Key"
        ));

        config.setExposedHeaders(Arrays.asList(
            "X-Correlation-ID",
            "X-Request-ID",
            "X-Rate-Limit-Limit",
            "X-Rate-Limit-Remaining",
            "X-Rate-Limit-Reset"
        ));

        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
