package com.pm.apigateway.config;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;
import org.jspecify.annotations.Nullable;

/**
 * AOT Configuration for API Gateway metadata precomputation.
 * Registers classes for reflection enabling faster startup at runtime.
 */
@Configuration
@ImportRuntimeHints(AotConfiguration.ApiGatewayRuntimeHints.class)
public class AotConfiguration {

    static class ApiGatewayRuntimeHints implements RuntimeHintsRegistrar {

        @Override
        public void registerHints(RuntimeHints hints, @Nullable ClassLoader classLoader) {
            // Resource hints
            hints.resources()
                .registerPattern("application*.properties")
                .registerPattern("application*.yml")
                .registerPattern("META-INF/spring/*");
        }
    }
}
