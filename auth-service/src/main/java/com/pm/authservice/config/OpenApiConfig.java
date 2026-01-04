package com.pm.authservice.config;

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
import org.springframework.core.env.Environment;

import java.util.List;

/**
 * OpenAPI/Swagger configuration for Auth Service.
 * Provides interactive API documentation at /swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    private final Environment environment;

    public OpenApiConfig(Environment environment) {
        this.environment = environment;
    }

    @Bean
    public OpenAPI authServiceOpenAPI() {
        String serverPort = environment.getProperty("server.port", "8084");
        return new OpenAPI()
                .info(new Info()
                        .title("Auth Service API")
                        .description("""
                                Authentication and Authorization Service for Social Media Platform.

                                ## Features
                                - User registration and login
                                - JWT token generation and validation
                                - Password management
                                - Session management

                                ## Authentication
                                Most endpoints require a valid JWT token in the Authorization header.
                                Use the /api/auth/login endpoint to obtain a token.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Social Media Backend Team")
                                .email("team@socialmedia.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server().url("http://localhost:" + serverPort).description("Local Development"),
                        new Server().url("http://localhost:8080").description("Via API Gateway")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT Authentication")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}

