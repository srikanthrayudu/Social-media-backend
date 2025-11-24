package com.pm.apigateway.config;

import com.pm.apigateway.security.JwtAuthFilter;
import com.pm.apigateway.security.RateLimitFilter;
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

import java.util.List;

@Configuration
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final RateLimitFilter rateLimitFilter;

    @Value("${security.testing.enabled:false}")
    private boolean testingModeEnabled;

    @Value("${security.testing.api-key:}")
    private String testingApiKey;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter, RateLimitFilter rateLimitFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.rateLimitFilter = rateLimitFilter;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**", "/api/webauthn/**").permitAll()
                .requestMatchers("/actuator/**").permitAll()  // Allow actuator endpoints
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()  // Allow Swagger UI
                .requestMatchers("/api/users/**").authenticated()  // Protect user service
                .requestMatchers("/api/media/**").authenticated()  // Protect media service
                .requestMatchers("/api/feed/**").authenticated()  // Protect feed service
                .anyRequest().permitAll()
            );

        // Add testing API key filter if testing mode is enabled
        if (testingModeEnabled && testingApiKey != null && !testingApiKey.isEmpty()) {
            http.addFilterBefore(new TestingApiKeyFilter(testingApiKey), UsernamePasswordAuthenticationFilter.class);
        }

        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterAfter(rateLimitFilter, JwtAuthFilter.class)
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration c = new CorsConfiguration();
        // SECURITY FIX: Use specific origins instead of "*"
        // Configure allowed origins via environment variable for flexibility
        String allowedOrigins = System.getenv().getOrDefault("CORS_ALLOWED_ORIGINS",
            "http://localhost:3000,http://localhost:5173,http://localhost:4200");
        c.setAllowedOrigins(List.of(allowedOrigins.split(",")));
        c.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        c.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "X-API-Key"));
        c.setAllowCredentials(true); // Enable credentials with specific origins
        c.setMaxAge(3600L); // Cache preflight requests for 1 hour
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", c);
        return source;
    }
}
