package com.example.socialgraphservice.infrastructure.integration;

import com.example.socialgraphservice.infrastructure.integration.client.FeedServiceClient;
import com.example.socialgraphservice.infrastructure.integration.client.UserServiceClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configuration for external service integrations
 */
@Configuration
public class IntegrationConfiguration {

    @Value("${services.user-service.url:http://localhost:8081}")
    private String userServiceUrl;

    @Value("${services.feed-service.url:http://localhost:8083}")
    private String feedServiceUrl;

    @Bean
    public RestClient userServiceRestClient() {
        return RestClient.builder()
            .baseUrl(userServiceUrl)
            .build();
    }

    @Bean
    public RestClient feedServiceRestClient() {
        return RestClient.builder()
            .baseUrl(feedServiceUrl)
            .build();
    }

    @Bean
    public UserServiceClient userServiceClient() {
        return new UserServiceClient(userServiceRestClient());
    }

    @Bean
    public FeedServiceClient feedServiceClient() {
        return new FeedServiceClient(feedServiceRestClient());
    }
}

