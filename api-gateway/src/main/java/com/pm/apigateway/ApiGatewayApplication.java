package com.pm.apigateway;

import com.pm.apigateway.config.GatewayProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * API Gateway Application.
 * Uses @EnableConfigurationProperties to explicitly register all configuration properties classes.
 */
@SpringBootApplication
@EnableConfigurationProperties({
        GatewayProperties.class
})
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
