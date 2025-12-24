package com.pm.authservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for Spring framework settings.
 * Immutable record-based configuration following Spring Boot 4 best practices.
 */
@ConfigurationProperties(prefix = "spring")
public record SpringProperties(
        H2Config h2
) {
    /**
     * H2 database console configuration.
     */
    public record H2Config(
            ConsoleConfig console
    ) {
        public H2Config {
            if (console == null) {
                console = new ConsoleConfig(false);
            }
        }

        public record ConsoleConfig(
                boolean enabled
        ) {}
    }

    // Provide defaults
    public SpringProperties {
        if (h2 == null) {
            h2 = new H2Config(null);
        }
    }
}

