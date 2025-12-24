package com.pm.feedservice.infrastructure.config;

import com.pm.feedservice.infrastructure.external.MLModelHttpClient;
import com.pm.feedservice.infrastructure.external.MediaServiceHttpClient;
import com.pm.feedservice.infrastructure.external.UserServiceHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * Configuration for declarative HTTP clients using @HttpExchange.
 * Creates proxy beans for service-to-service communication.
 */
@Configuration
public class HttpClientConfig {

    /**
     * Create MediaServiceHttpClient proxy backed by RestClient.
     */
    @Bean
    public MediaServiceHttpClient mediaServiceHttpClient(FeedServiceProperties properties) {
        RestClient restClient = RestClient.builder()
                .baseUrl(properties.media().baseUrl())
                .build();

        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(MediaServiceHttpClient.class);
    }

    /**
     * Create UserServiceHttpClient proxy backed by RestClient.
     */
    @Bean
    public UserServiceHttpClient userServiceHttpClient(FeedServiceProperties properties) {
        RestClient restClient = RestClient.builder()
                .baseUrl(properties.user().baseUrl())
                .build();

        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(UserServiceHttpClient.class);
    }

    /**
     * Create MLModelHttpClient proxy backed by RestClient.
     */
    @Bean
    public MLModelHttpClient mlModelHttpClient(FeedServiceProperties properties) {
        RestClient restClient = RestClient.builder()
                .baseUrl(properties.ml().baseUrl())
                .build();

        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(MLModelHttpClient.class);
    }
}

