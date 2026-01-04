package com.pm.apigateway.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;

import java.util.List;

/**
 * OpenAPI/Swagger configuration for API Gateway.
 * Provides interactive API documentation at /swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    private final Environment environment;

    public OpenApiConfig(Environment environment) {
        this.environment = environment;
    }

    @Bean
    @Primary
    public OpenAPI apiGatewayOpenAPI() {
        String serverPort = environment.getProperty("server.port", "8080");
        return new OpenAPI()
                .info(new Info()
                        .title("Social Media Platform - API Gateway")
                        .description("""
                                Central API Gateway for Social Media Platform.

                                ## Overview
                                This is the main entry point for all client applications.
                                All requests are routed through this gateway to the appropriate microservices.

                                ## Backend Services
                                - **Auth Service** (8084): Authentication and authorization
                                - **User Service** (8081): User profile management
                                - **Media Service** (8082): Media upload and processing
                                - **Feed Service** (8083): Personalized feed generation
                                - **Comment Service** (8085): Comments and replies
                                - **Social Graph Service** (8086): Follow/unfollow, connections
                                - **Messaging Service** (8087): Direct messages
                                - **ML Model Service** (5000): Content ranking

                                ## Authentication
                                Use Bearer token authentication. Obtain token from /api/auth/login
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Social Media Backend Team")
                                .email("team@socialmedia.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server().url("http://localhost:" + serverPort).description("API Gateway")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT Authentication")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}

