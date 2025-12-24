package com.pm.authservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // CORS is handled by API Gateway - no need to configure it here
    // This prevents duplicate CORS headers when requests go through the gateway

}

