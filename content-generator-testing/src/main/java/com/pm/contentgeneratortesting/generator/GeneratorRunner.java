package com.pm.contentgeneratortesting.generator;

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

    public GeneratorRunner(ContentGenProperties props, RandomReelGenerator generator, MediaServiceClient client) {
        this.props = props;
        this.generator = generator;
        this.client = client;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Content generator starting: count={}, concurrent={}, delay={}ms -> {}",
                props.getCount(), props.getConcurrent(), props.getDelayMillis(), props.fullUploadUrl());
        ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, props.getConcurrent()));
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < props.getCount(); i++) {
            futures.add(pool.submit(() -> {
                try {
                    RandomReelGenerator.Payload p = generator.next();
                    client.upload(p.bytes(), p.filename(), p.creatorId(), p.title(), p.description(),
                            p.hashtags(), p.tags(), p.categoryBoxes());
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
