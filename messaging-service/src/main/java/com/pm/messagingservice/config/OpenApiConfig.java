package com.pm.messagingservice.config;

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
 * OpenAPI/Swagger configuration for Messaging Service.
 * Provides interactive API documentation at /swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    private final Environment environment;

    public OpenApiConfig(Environment environment) {
        this.environment = environment;
    }

    @Bean
    public OpenAPI messagingServiceOpenAPI() {
        String serverPort = environment.getProperty("server.port", "8087");
        return new OpenAPI()
                .info(new Info()
                        .title("Messaging Service API")
                        .description("""
                                Real-time Messaging Service for Social Media Platform.

                                ## Features
                                - Direct messages between users
                                - Group conversations
                                - Real-time WebSocket support
                                - Message read receipts
                                - Message history

                                ## WebSocket
                                Connect to /ws endpoint for real-time messaging.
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

