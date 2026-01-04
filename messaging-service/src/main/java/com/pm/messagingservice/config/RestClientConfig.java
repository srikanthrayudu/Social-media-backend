package com.pm.messagingservice.config;

import com.pm.messagingservice.infrastructure.external.UserServiceHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * Configuration for REST clients using Spring HTTP Interfaces.
 */
@Configuration
public class RestClientConfig {

    private final String userServiceUrl;

    public RestClientConfig(MessagingProperties properties) {
        this.userServiceUrl = properties.services().userService().url();
    }

    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);

        return builder
                .requestFactory(factory)
                .build();
    }

    /**
     * Create UserServiceHttpClient proxy backed by RestClient.
     */
    @Bean
    public UserServiceHttpClient userServiceHttpClient() {
        RestClient restClient = RestClient.builder()
                .baseUrl(userServiceUrl)
                .build();

        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(UserServiceHttpClient.class);
    }
}
