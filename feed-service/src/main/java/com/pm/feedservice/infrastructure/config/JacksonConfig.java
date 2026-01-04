package com.pm.feedservice.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Jackson 3 configuration for JSON serialization/deserialization.
 *
 * Jackson 3 has built-in Java 8+ date/time support (no separate module needed).
 * Uses explicit configuration for AOT/native-image compatibility.
 */
@Configuration
public class JacksonConfig {

    /**
     * Provides a configured ObjectMapper bean.
     *
     * Features:
     * - Java 8+ date/time support is built into Jackson 3
     * - ISO-8601 date format (no timestamps) via DateTimeFeature
     * - Lenient parsing (ignores unknown properties for forward compatibility)
     * - SNAKE_CASE naming for ML model API compatibility (rankedReels -> ranked_reels)
     */
    @Bean
    public ObjectMapper objectMapper() {
        return JsonMapper.builder()
            .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .build();
    }
}

