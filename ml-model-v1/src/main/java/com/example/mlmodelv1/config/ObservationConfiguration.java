package com.example.mlmodelv1.config;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.aop.ObservedAspect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Micrometer Observation support.
 * Enables @Observed annotation processing.
 */
@Configuration
public class ObservationConfiguration {

    /**
     * Creates the ObservedAspect bean to enable @Observed annotation processing.
     * This is required for Spring Boot 4.x / Spring Framework 7 observability.
     */
    @Bean
    ObservedAspect observedAspect(ObservationRegistry observationRegistry) {
        return new ObservedAspect(observationRegistry);
    }
}

