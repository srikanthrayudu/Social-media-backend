package com.pm.contentgeneratortesting;

import com.pm.contentgeneratortesting.config.ContentGenProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

/**
 * Content Generator Testing Application.
 * Uses @EnableConfigurationProperties to explicitly register all configuration properties classes.
 */
@SpringBootApplication
@EnableConfigurationProperties({
        ContentGenProperties.class
})
public class ContentGeneratorTestingApplication {

    public static void main(String[] args) {
        SpringApplication.run(ContentGeneratorTestingApplication.class, args);
    }

    @Bean
    RestClient restClient(RestClient.Builder builder) {
        return builder.build();
    }
}
