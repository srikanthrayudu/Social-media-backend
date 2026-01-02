package com.pm.userservice.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

/**
 * RestClient configuration for service-to-service communication.
 * Modern alternative to RestTemplate, recommended for Spring 7.
 *
 * Spring Boot 4.x compliant - provides RestClient.Builder bean explicitly.
 */
@Configuration
public class RestClientConfig {

    /**
     * Provides RestClient.Builder bean.
     * In Spring Boot 4.x, this needs to be explicitly defined.
     */
    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);

        return builder
                .requestFactory(factory)
                .build();
    }
}
