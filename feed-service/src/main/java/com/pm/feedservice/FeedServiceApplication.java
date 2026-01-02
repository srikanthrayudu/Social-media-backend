package com.pm.feedservice;

import com.pm.feedservice.infrastructure.config.FeedServiceProperties;
import com.pm.feedservice.infrastructure.config.UserSyncProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Feed Service Application.
 * Uses @EnableConfigurationProperties to explicitly register all configuration properties classes.
 * Uses @EnableScheduling for Duration-based cache cleanup and scaling.
 *
 * Note: Spring Cloud auto-configurations are excluded due to Spring Cloud / Spring Boot 4.x
 * compatibility issues. Spring Cloud references classes that have been moved in Spring Boot 4.x.
 */
@SpringBootApplication(excludeName = {
        "org.springframework.cloud.autoconfigure.LifecycleMvcEndpointAutoConfiguration",
        "org.springframework.cloud.autoconfigure.RefreshAutoConfiguration",
        "org.springframework.cloud.client.discovery.simple.SimpleDiscoveryClientAutoConfiguration",
        "org.springframework.cloud.client.discovery.composite.CompositeDiscoveryClientAutoConfiguration",
        "org.springframework.cloud.client.serviceregistry.ServiceRegistryAutoConfiguration",
        "org.springframework.cloud.client.CommonsClientAutoConfiguration",
        "org.springframework.cloud.commons.config.CommonsConfigAutoConfiguration"
})
@EnableScheduling
@EnableConfigurationProperties({
        FeedServiceProperties.class,
        UserSyncProperties.class
})
public class FeedServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FeedServiceApplication.class, args);
    }
}
