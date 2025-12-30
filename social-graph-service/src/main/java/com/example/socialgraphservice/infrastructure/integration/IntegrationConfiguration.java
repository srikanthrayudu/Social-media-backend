package com.example.socialgraphservice.infrastructure.integration;

import com.example.socialgraphservice.infrastructure.config.SocialGraphIntegrationProperties;
import com.example.socialgraphservice.infrastructure.integration.client.FeedServiceClient;
import com.example.socialgraphservice.infrastructure.integration.client.UserServiceClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configuration for external service integrations
 */
@Configuration
public class IntegrationConfiguration {

    private final String userServiceUrl;
    private final String feedServiceUrl;

    public IntegrationConfiguration(SocialGraphIntegrationProperties properties) {
        this.userServiceUrl = properties.userService().url();
        this.feedServiceUrl = properties.feedService().url();
    }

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

