package com.pm.contentgeneratortesting.generator;

import com.pm.contentgeneratortesting.client.AuthServiceClient;
import com.pm.contentgeneratortesting.client.MediaServiceClient;
import com.pm.contentgeneratortesting.config.ContentGenProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Component
@ConditionalOnProperty(prefix = "contentgen", name = "enabled", havingValue = "true")
public class GeneratorRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(GeneratorRunner.class);

    private final ContentGenProperties props;
    private final RandomReelGenerator generator;
    private final MediaServiceClient client;
    private final AuthServiceClient authClient;

    public GeneratorRunner(ContentGenProperties props, RandomReelGenerator generator,
                          MediaServiceClient client, AuthServiceClient authClient) {
        this.props = props;
        this.generator = generator;
        this.client = client;
        this.authClient = authClient;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Content generator starting: count={}, concurrent={}, delay={}ms -> {}",
                props.getCount(), props.getConcurrent(), props.getDelayMillis(), props.fullUploadUrl());

        if (props.isUseGateway()) {
            log.info("Using API Gateway: {}", props.getGatewayBaseUrl());

            // Authenticate with auth-service first
            if (props.isAuthenticateFirst() && (props.getJwtToken() == null || props.getJwtToken().isBlank())) {
                log.info("Authenticating with auth-service...");
                try {
                    log.info("Logging in with credentials: username={}", props.getAuthUsername());
                    String token = authClient.login(props.getAuthUsername(), props.getAuthPassword());

                    // Set the token for use in uploads
                    props.setJwtToken(token);
                    log.info("✅ Authentication successful! JWT token obtained.");
                } catch (Exception e) {
                    log.error("❌ Authentication failed: {}", e.getMessage());

                    // Check if we have fallback API key
                    if (props.getApiKey() != null && !props.getApiKey().isBlank()) {
                        log.warn("⚠️  Will fallback to API key authentication for testing");
                    } else {
                        log.error("No API key configured either. Uploads will likely fail!");
                    }
                }
            } else if (props.getJwtToken() != null && !props.getJwtToken().isBlank()) {
                log.info("Using pre-configured JWT token");
            } else if (props.getApiKey() != null && !props.getApiKey().isBlank()) {
                log.info("Using API key authentication (testing mode)");
            }
        } else {
            log.info("Directly calling media-service: {}", props.getBaseUrl());
        }

        ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, props.getConcurrent()));
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < props.getCount(); i++) {
            futures.add(pool.submit(() -> {
                try {
                    RandomReelGenerator.Payload p = generator.next();
                    client.upload(p.bytes(), p.filename(), p.creatorId(), p.title(), p.description(),
                            p.hashtags(), p.tags(), p.categoryBoxes(),
                            p.language(), p.visibility(), p.location());
                } catch (Exception e) {
                    log.warn("Generation task failed: {}", e.getMessage());
                }
            }));
            if (props.getDelayMillis() > 0) {
                try { Thread.sleep(props.getDelayMillis()); } catch (InterruptedException ignored) {}
            }
        }
        for (Future<?> f : futures) {
            try { f.get(); } catch (Exception e) { log.warn("Task error: {}", e.getMessage()); }
        }
        pool.shutdown();
        log.info("Content generator finished");
    }
}
