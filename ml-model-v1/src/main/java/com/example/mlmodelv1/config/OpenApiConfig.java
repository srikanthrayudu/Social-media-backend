package com.example.mlmodelv1.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.util.List;

/**
 * OpenAPI/Swagger configuration for ML Model Service.
 * Provides interactive API documentation at /swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    private final Environment environment;

    public OpenApiConfig(Environment environment) {
        this.environment = environment;
    }

    @Bean
    public OpenAPI mlModelServiceOpenAPI() {
        String serverPort = environment.getProperty("server.port", "5000");
        return new OpenAPI()
                .info(new Info()
                        .title("ML Model Service API")
                        .description("""
                                Machine Learning Model Service for Social Media Platform.

                                ## Features
                                - Feed ranking and personalization
                                - Content recommendation
                                - Engagement prediction
                                - User interest modeling

                                ## Usage
                                This service is primarily called by the Feed Service
                                to rank and personalize content for users.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Social Media Backend Team")
                                .email("team@socialmedia.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server().url("http://localhost:" + serverPort).description("Local Development")))
                .components(new Components());
    }
}

