package com.pm.contentgeneratortesting.generator;

import com.pm.contentgeneratortesting.client.AuthServiceClient;
import com.pm.contentgeneratortesting.client.MediaServiceClient;
import com.pm.contentgeneratortesting.config.ContentGenProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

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
                props.count(), props.concurrent(), props.delayMillis(), props.fullUploadUrl());

        // Check if reuse video URL mode is enabled
        if (props.reuseVideoUrl()) {
            if (props.sharedMediaUrl() == null || props.sharedMediaUrl().isBlank()) {
                log.error("❌ Reuse video URL mode enabled but sharedMediaUrl not configured!");
                log.error("Please set: contentgen.shared-media-url=<your-minio-url>");
                return;
            }
            log.info("🎥 REUSE VIDEO URL MODE ENABLED");
            log.info("   Shared video: {}", props.sharedMediaUrl());
            log.info("   Shared thumbnail: {}", props.sharedThumbnailUrl());
            log.info("   Duration: {}s", props.sharedDurationSeconds());
            log.info("   All {} reels will reference the same video file", props.count());
        }

        // Authenticate and get creator ID and dynamic JWT token
        String actualCreatorId = null;
        String dynamicJwtToken = null;

        if (props.useGateway()) {
            log.info("Using API Gateway: {}", props.gatewayBaseUrl());

            // Authenticate with auth-service first
            if (props.authenticateFirst() && (props.jwtToken() == null || props.jwtToken().isBlank())) {
                log.info("Authenticating with auth-service...");
                try {
                    log.info("Logging in with credentials: username={}", props.authUsername());
                    var authResponse = authClient.login(props.authUsername(), props.authPassword());

                    // Store the token locally for use in uploads
                    dynamicJwtToken = authResponse.token();

                    // Use the authenticated user's ID as creatorId
                    if (authResponse.userId() != null) {
                        actualCreatorId = String.valueOf(authResponse.userId());
                        log.info("✅ Authentication successful! JWT token obtained. Using creatorId: {}",
                                actualCreatorId);
                    } else {
                        // Fallback: use username as creatorId
                        actualCreatorId = props.authUsername();
                        log.info("✅ Authentication successful! JWT token obtained.");
                        log.warn("⚠️  User ID not in auth response. Using username as creatorId: {}", actualCreatorId);
                    }
                } catch (Exception e) {
                    log.error("❌ Authentication failed: {}", e.getMessage());

                    // Check if we have fallback API key
                    if (props.apiKey() != null && !props.apiKey().isBlank()) {
                        log.warn("⚠️  Will fallback to API key authentication for testing");
                    } else {
                        log.error("No API key configured either. Uploads will likely fail!");
                    }
                }
            } else if (props.jwtToken() != null && !props.jwtToken().isBlank()) {
                log.info("Using pre-configured JWT token");
            } else if (props.apiKey() != null && !props.apiKey().isBlank()) {
                log.info("Using API key authentication (testing mode)");
            }
        } else {
            log.info("Directly calling media-service: {}", props.baseUrl());
        }

        final String finalToken = dynamicJwtToken;

        // If seed-by-category is configured, run that mode
        if (props.seedCountPerCategory() > 0 && props.seedCategories() != null
                && !props.seedCategories().isBlank()) {
            List<String> categories = Arrays.stream(props.seedCategories().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .collect(Collectors.toList());
            int perCat = props.seedCountPerCategory();
            log.info("Seed-by-category mode: {} categories, {} per category", categories.size(), perCat);

            // Preload sample file bytes once if provided
            byte[] sampleBytes = null;
            String sampleFilename = null;
            if (props.sampleFile() != null && !props.sampleFile().isBlank()) {
                Path p = Path.of(props.sampleFile());
                if (Files.exists(p)) {
                    sampleBytes = Files.readAllBytes(p);
                    sampleFilename = p.getFileName().toString();
                    log.info("Using sample file for all uploads: {} ({} bytes)", sampleFilename, sampleBytes.length);
                }
            }

            final byte[] sharedSampleBytes = sampleBytes;
            final String sharedSampleFilename = sampleFilename;
            final String finalCreatorId = actualCreatorId;

            for (String cat : categories) {
                log.info("-- Category: {} --", cat);
                ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor();
                List<Future<?>> futures = new ArrayList<>();
                for (int i = 0; i < perCat; i++) {
                    futures.add(pool.submit(() -> {
                        try {
                            RandomReelGenerator.Payload p = generator.next(finalCreatorId);
                            // Override categoryBoxes with the requested category
                            List<String> cats = List.of(cat);

                            // Check if reuse video URL mode is enabled
                            if (props.reuseVideoUrl()) {
                                // Metadata-only upload - reuse shared video URLs
                                client.uploadMetadataOnly(
                                        p.creatorId(), p.title(), p.description(),
                                        p.hashtags(), p.tags(), cats,
                                        p.language(), p.visibility(), p.location(),
                                        props.sharedMediaUrl(),
                                        props.sharedThumbnailUrl(),
                                        props.sharedDurationSeconds(),
                                        finalToken);
                            } else {
                                // Regular upload with file
                                byte[] bytes;
                                String fname;
                                if (sharedSampleBytes != null) {
                                    bytes = sharedSampleBytes;
                                    fname = sharedSampleFilename != null ? sharedSampleFilename : p.filename();
                                } else {
                                    bytes = p.bytes();
                                    fname = p.filename();
                                }

                                client.upload(bytes, fname, p.creatorId(), p.title(), p.description(),
                                        p.hashtags(), p.tags(), cats, p.language(), p.visibility(), p.location(),
                                        finalToken);
                            }
                        } catch (Exception e) {
                            log.warn("Generation task failed (category {}): {}", cat, e.getMessage());
                        }
                    }));
                    if (props.delayMillis() > 0) {
                        try {
                            Thread.sleep(props.delayMillis());
                        } catch (InterruptedException ignored) {
                        }
                    }
                }
                for (Future<?> f : futures) {
                    try {
                        f.get();
                    } catch (Exception e) {
                        log.warn("Task error: {}", e.getMessage());
                    }
                }
                pool.shutdown();
            }

            log.info("Seed-by-category generation finished");
            return;
        }

        // Default mode (existing behavior)
        ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor();
        List<Future<?>> futures = new ArrayList<>();

        final String finalCreatorId = actualCreatorId;

        for (int i = 0; i < props.count(); i++) {
            futures.add(pool.submit(() -> {
                try {
                    RandomReelGenerator.Payload p = generator.next(finalCreatorId);

                    // Check if reuse video URL mode is enabled
                    if (props.reuseVideoUrl()) {
                        // Metadata-only upload - reuse shared video URLs
                        client.uploadMetadataOnly(
                                p.creatorId(), p.title(), p.description(),
                                p.hashtags(), p.tags(), p.categoryBoxes(),
                                p.language(), p.visibility(), p.location(),
                                props.sharedMediaUrl(),
                                props.sharedThumbnailUrl(),
                                props.sharedDurationSeconds(),
                                finalToken);
                    } else {
                        // Regular upload with file
                        client.upload(p.bytes(), p.filename(), p.creatorId(), p.title(), p.description(),
                                p.hashtags(), p.tags(), p.categoryBoxes(),
                                p.language(), p.visibility(), p.location(),
                                finalToken);
                    }
                } catch (Exception e) {
                    log.warn("Generation task failed: {}", e.getMessage());
                }
            }));
            if (props.delayMillis() > 0) {
                try {
                    Thread.sleep(props.delayMillis());
                } catch (InterruptedException ignored) {
                }
            }
        }
        for (Future<?> f : futures) {
            try {
                f.get();
            } catch (Exception e) {
                log.warn("Task error: {}", e.getMessage());
            }
        }
        pool.shutdown();
        log.info("Content generator finished");
    }
}
