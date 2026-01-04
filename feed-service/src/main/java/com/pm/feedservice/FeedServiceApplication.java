package com.pm.feedservice;

import com.pm.feedservice.infrastructure.config.FeedServiceProperties;
import com.pm.feedservice.infrastructure.config.UserSyncProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.grpc.autoconfigure.server.security.GrpcSecurityAutoConfiguration;

/**
 * Feed Service Application.
 * Uses @EnableConfigurationProperties to explicitly register all configuration properties classes.
 * Uses @EnableScheduling for Duration-based cache cleanup and scaling.
 *
 * Note: Spring Cloud dependencies are excluded in pom.xml due to Spring Boot 4.x compatibility issues.
 * Note: GrpcSecurityAutoConfiguration is excluded due to Spring Boot 4.x compatibility issues
 *       (it references org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration
 *       which has been moved in Spring Boot 4.0).
 */
@SpringBootApplication(exclude = {GrpcSecurityAutoConfiguration.class})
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
