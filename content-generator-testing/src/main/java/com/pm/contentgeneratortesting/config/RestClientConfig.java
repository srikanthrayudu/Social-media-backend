package com.pm.contentgeneratortesting.config;

import com.pm.contentgeneratortesting.client.AuthServiceHttpInterface;
import com.pm.contentgeneratortesting.client.MediaServiceHttpInterface;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * Configuration for HTTP clients using Spring HTTP Interfaces.
 */
@Configuration
public class RestClientConfig {

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        return builder.build();
    }

    /**
     * Create AuthServiceHttpInterface proxy for direct auth-service access.
     */
    @Bean
    public AuthServiceHttpInterface authServiceHttpInterface(ContentGenProperties props) {
        String baseUrl = props.useGateway() ? props.gatewayBaseUrl() : props.authServiceUrl();
        RestClient restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();

        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(AuthServiceHttpInterface.class);
    }

    /**
     * Create MediaServiceHttpInterface proxy for media uploads.
     */
    @Bean
    public MediaServiceHttpInterface mediaServiceHttpInterface(ContentGenProperties props) {
        String baseUrl = props.useGateway() ? props.gatewayBaseUrl() : props.baseUrl();
        RestClient restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();

        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(MediaServiceHttpInterface.class);
    }
}
