package com.pm.userservice.infrastructure.config;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Jackson 3.x configuration for JSON serialization/deserialization.
 *
 * Jackson 3 uses JsonMapper.builder() pattern for configuration.
 * Spring Boot 4.x provides auto-configured ObjectMapper with JSR310 support built-in.
 */
@Configuration
public class JacksonConfig {

    /**
     * Provides a configured ObjectMapper bean.
     *
     * Features:
     * - Java 8+ date/time support is built into Jackson 3
     * - ISO-8601 date format (no timestamps) via DateTimeFeature
     */
    @Bean
    public ObjectMapper objectMapper() {
        return JsonMapper.builder()
            .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
            .build();
    }
}
