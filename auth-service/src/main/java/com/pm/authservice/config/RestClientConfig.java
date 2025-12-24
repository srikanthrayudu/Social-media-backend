package com.pm.authservice.config;

import com.pm.authservice.client.UserServiceHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(5000);

        return builder
                .requestFactory(factory)
                .build();
    }

    @Bean
    public UserServiceHttpClient userServiceHttpClient(
            RestClient.Builder builder,
            ServicesProperties servicesProperties) {

        RestClient client = builder.baseUrl(servicesProperties.userService().url()).build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(client))
                .build()
                .createClient(UserServiceHttpClient.class);
    }
}
