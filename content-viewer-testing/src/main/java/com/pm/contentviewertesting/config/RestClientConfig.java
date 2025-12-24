package com.pm.contentviewertesting.config;

import com.pm.contentviewertesting.client.AuthServiceHttpClient;
import com.pm.contentviewertesting.client.FeedServiceHttpClient;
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
     * Create FeedServiceHttpClient proxy.
     */
    @Bean
    public FeedServiceHttpClient feedServiceHttpClient(ViewerProperties props) {
        String baseUrl = props.useGateway() ? props.gatewayBaseUrl() : props.baseUrl();
        RestClient restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();

        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(FeedServiceHttpClient.class);
    }

    /**
     * Create AuthServiceHttpClient proxy.
     */
    @Bean
    public AuthServiceHttpClient authServiceHttpClient(ViewerProperties props) {
        String baseUrl = props.gatewayBaseUrl();
        RestClient restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();

        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(AuthServiceHttpClient.class);
    }
}
