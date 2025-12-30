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
 */
@SpringBootApplication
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
