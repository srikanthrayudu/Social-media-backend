package com.pm.contentviewertesting;

import com.pm.contentviewertesting.client.AuthClient;
import com.pm.contentviewertesting.client.FeedClient;
import com.pm.contentviewertesting.config.ViewerProperties;
import com.pm.contentviewertesting.dto.InteractionRequest;
import com.pm.contentviewertesting.dto.InteractionType;
import com.pm.contentviewertesting.dto.ReelDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

import java.time.OffsetDateTime;
import java.util.List;

@SpringBootApplication
@EnableConfigurationProperties(ViewerProperties.class)
public class ContentViewerTestingApplication {

    private static final Logger log = LoggerFactory.getLogger(ContentViewerTestingApplication.class);

    @Value("${viewer.use-gateway:false}")
    private boolean useGateway;

    @Value("${viewer.auth-enabled:false}")
    private boolean authEnabled;

    @Value("${viewer.auth-username:testuser}")
    private String authUsername;

    @Value("${viewer.auth-password:Test123!}")
    private String authPassword;

    @Value("${viewer.jwt-token:#{null}}")
    private String jwtToken;

    public static void main(String[] args) {
        SpringApplication.run(ContentViewerTestingApplication.class, args);
    }

    @Bean
    RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    CommandLineRunner demo(FeedClient feedClient, AuthClient authClient) {
        return args -> {
            log.info("========================================");
            log.info("Content Viewer Testing Application");
            log.info("========================================");
            log.info("Mode: {}", useGateway ? "API Gateway" : "Direct");
            log.info("Auth: {}", authEnabled ? "Enabled" : "Disabled");

            // Authenticate if using gateway and auth is enabled
            if (useGateway && authEnabled && (jwtToken == null || jwtToken.isEmpty())) {
                log.info("Authenticating user: {}", authUsername);
                String token = authClient.login(authUsername, authPassword);
                if (token == null || token.isEmpty()) {
                    log.error("Failed to authenticate. Cannot proceed with gateway testing.");
                    log.error("Please ensure:");
                    log.error("  1. Auth service is running");
                    log.error("  2. API Gateway is running");
                    log.error("  3. Credentials are correct (user: {}, password: {})", authUsername, authPassword);
                    return;
                }
                log.info("Authentication successful. Token acquired.");
                // Set the token for the feed client to use
                System.setProperty("viewer.jwt-token", token);
            } else if (jwtToken != null && !jwtToken.isEmpty()) {
                log.info("Using pre-configured JWT token");
            }

            log.info("========================================");

            String user = "demo-user";
            try {
                log.info("Fetching feed for user: {}", user);
                List<ReelDto> feed = feedClient.getFeed(user, 5);
                log.info("✓ Fetched {} reel(s) for {}", feed.size(), user);

                if (feed.isEmpty()) {
                    log.warn("No reels found in feed. Consider running content-generator-testing first.");
                } else {
                    feed.stream().limit(3).forEach(r -> log.info("  - {}", r));

                    // Post interaction
                    ReelDto first = feed.get(0);
                    InteractionRequest req = new InteractionRequest();
                    req.userId = user;
                    req.reelId = first.id;
                    req.type = InteractionType.LIKE;
                    req.value = 1L;
                    req.timestamp = OffsetDateTime.now();

                    log.info("Posting interaction: {} on reel {}", req.type, first.id);
                    feedClient.postInteraction(req);
                    log.info("✓ Interaction posted successfully");
                }

                log.info("========================================");
                log.info("Content Viewer Test Completed Successfully!");
                log.info("========================================");
            } catch (Exception e) {
                log.error("========================================");
                log.error("Content Viewer Test Failed!");
                log.error("========================================");
                log.error("Error: {}", e.getMessage());
                if (useGateway) {
                    log.error("");
                    log.error("If you're seeing authentication errors:");
                    log.error("  1. Verify API Gateway is running on port 8080");
                    log.error("  2. Verify Feed Service is running on port 8083");
                    log.error("  3. Check if auth is properly configured");
                    log.error("  4. Set viewer.auth-enabled=true and provide credentials");
                }
                throw e;
            }
        };
    }
}
