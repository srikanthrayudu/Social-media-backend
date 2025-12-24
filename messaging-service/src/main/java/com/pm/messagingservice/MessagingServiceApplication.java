package com.pm.messagingservice;

import com.pm.messagingservice.config.MessagingProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Messaging Service Application.
 * Uses @EnableConfigurationProperties to explicitly register all configuration properties classes.
 */
@SpringBootApplication
@EnableMongoAuditing
@EnableAsync
@EnableConfigurationProperties({
        MessagingProperties.class
})
public class MessagingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MessagingServiceApplication.class, args);
    }
}
