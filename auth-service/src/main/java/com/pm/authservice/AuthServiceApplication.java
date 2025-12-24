package com.pm.authservice;

import com.pm.authservice.config.AuthProperties;
import com.pm.authservice.config.ServicesProperties;
import com.pm.authservice.config.SpringProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Auth Service Application.
 * Uses @EnableConfigurationProperties to explicitly register all configuration properties classes.
 */
@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties({
        AuthProperties.class,
        ServicesProperties.class,
        SpringProperties.class
})
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
