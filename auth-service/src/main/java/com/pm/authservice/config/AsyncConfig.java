package com.pm.authservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Enable async processing for webhook notifications
 */
@Configuration
@EnableAsync
public class AsyncConfig {
    // Async enabled for @Async methods in webhook service
}

