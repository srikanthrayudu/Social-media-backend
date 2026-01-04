package com.pm.mediaservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.cfg.JsonNodeFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Jackson 3 configuration for JSON serialization/deserialization.
 *
 * <p>This configuration follows production-grade standards for Spring Boot 4 and Jackson 3:</p>
 * <ul>
 *   <li>Java records are fully supported with explicit visibility configuration</li>
 *   <li>No Jackson annotations required - all configuration is explicit</li>
 *   <li>AOT and native-image friendly (no reflection-heavy features)</li>
 *   <li>Immutable DTOs work seamlessly via constructor-based deserialization</li>
 * </ul>
 *
 * <p><strong>Architecture:</strong> HTTP JSON → DTO (record) → Mapper → Domain</p>
 *
 * @see tools.jackson.databind.json.JsonMapper
 */
@Configuration
public class JacksonConfig {

    /**
     * Provides a configured JsonMapper bean for JSON serialization/deserialization.
     *
     * <p>Configuration details:</p>
     * <ul>
     *   <li><strong>Date/Time:</strong> ISO-8601 format (not timestamps) via DateTimeFeature</li>
     *   <li><strong>Unknown Properties:</strong> Ignored for forward compatibility</li>
     *   <li><strong>Records:</strong> Full support via auto-detected record accessors</li>
     *   <li><strong>Property Naming:</strong> camelCase (matches Java record component names)</li>
     *   <li><strong>Enums:</strong> Unknown enum values read as null for forward compatibility</li>
     *   <li><strong>Order:</strong> Sorted map entries for predictable output</li>
     * </ul>
     *
     * @return configured JsonMapper instance
     */
    @Bean
    @Primary
    public JsonMapper jsonMapper() {
        return JsonMapper.builder()
            // Date/Time: ISO-8601 format for better interoperability (Jackson 3 uses DateTimeFeature)
            .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DateTimeFeature.WRITE_DURATIONS_AS_TIMESTAMPS)

            // Lenient deserialization for forward compatibility
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)

            // Enum handling: unknown values become null instead of throwing (forward compatibility)
            .enable(EnumFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL)

            // Record support: Jackson 3 automatically detects record accessors
            // No additional configuration needed for Java records

            // Property naming: camelCase (default, explicit for clarity)
            .propertyNamingStrategy(PropertyNamingStrategies.LOWER_CAMEL_CASE)

            // Consistent ordering for predictable JSON output (useful for caching, testing)
            .enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
            .enable(JsonNodeFeature.WRITE_PROPERTIES_SORTED)

            // Strict number handling: use BigDecimal for floats for precision
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .enable(JsonNodeFeature.USE_BIG_DECIMAL_FOR_FLOATS)

            // Strict parsing: fail on duplicate tree keys
            .enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)

            .build();
    }
}

