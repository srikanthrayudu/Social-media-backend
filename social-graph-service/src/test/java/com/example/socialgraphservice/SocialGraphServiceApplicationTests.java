package com.example.socialgraphservice;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Application Context Tests
 *
 * Verifies that the Spring application context loads correctly
 * with all required beans and configurations.
 *
 * Optimized for Java 25 / Spring Boot 4 / Spring 7
 */
@Tag("unit")
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Social Graph Service Application Tests")
class SocialGraphServiceApplicationTests {

	@Test
	@DisplayName("Application context should load successfully")
	void contextLoads() {
		// Context loads successfully if no exception is thrown
	}

	@Test
	@DisplayName("Application should start without errors")
	void applicationStarts() {
		// Application starts if context loads
		SocialGraphServiceApplication.main(new String[]{
			"--spring.profiles.active=test"
		});
	}
}
