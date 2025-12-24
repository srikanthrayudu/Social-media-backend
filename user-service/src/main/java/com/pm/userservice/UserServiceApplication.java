package com.pm.userservice;

import com.pm.userservice.config.UserServiceProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;

/**
 * User Service Application.
 * Uses @EnableConfigurationProperties to explicitly register all configuration properties classes.
 */
@SpringBootApplication
@EnableCaching
@EnableConfigurationProperties({
        UserServiceProperties.class
})
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
