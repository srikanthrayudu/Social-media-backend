package com.example.socialgraphservice;

import com.example.socialgraphservice.infrastructure.config.SocialGraphIntegrationProperties;
import com.example.socialgraphservice.infrastructure.config.SocialGraphProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Social Graph Service Application.
 * Uses @EnableConfigurationProperties to explicitly register all configuration properties classes.
 */
@SpringBootApplication
@EnableConfigurationProperties({
		SocialGraphProperties.class,
		SocialGraphIntegrationProperties.class
})
public class SocialGraphServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SocialGraphServiceApplication.class, args);
	}
}
