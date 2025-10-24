package com.pm.contentgeneratortesting;

import com.pm.contentgeneratortesting.config.ContentGenProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@EnableConfigurationProperties(ContentGenProperties.class)
public class ContentGeneratorTestingApplication {

    public static void main(String[] args) {
        SpringApplication.run(ContentGeneratorTestingApplication.class, args);
    }

    @Bean
    RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
