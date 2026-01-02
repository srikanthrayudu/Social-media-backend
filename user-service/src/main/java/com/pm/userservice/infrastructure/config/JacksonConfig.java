package com.pm.userservice.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Jackson configuration for JSON serialization/deserialization.
 *
 * In Spring Boot 4.x, ObjectMapper may need to be explicitly configured
 * for certain use cases.
 */
@Configuration
public class JacksonConfig {

    /**
     * Provides a configured ObjectMapper bean.
     *
     * Features:
     * - Java 8+ date/time support via JavaTimeModule
     * - ISO-8601 date format (no timestamps)
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}

