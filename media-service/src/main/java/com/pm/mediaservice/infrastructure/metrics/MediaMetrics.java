package com.pm.mediaservice.infrastructure.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class MediaMetrics {

    private final Counter reelUploadCounter;
    private final Counter postUploadCounter;
    private final Counter uploadFailureCounter;
    private final Timer uploadDurationTimer;
    private final Counter imageProcessingCounter;
    private final Counter thumbnailGenerationCounter;

    public MediaMetrics(MeterRegistry meterRegistry) {
        this.reelUploadCounter = Counter.builder("media.reel.uploads")
            .description("Total number of reel uploads")
            .tag("type", "reel")
            .register(meterRegistry);

        this.postUploadCounter = Counter.builder("media.post.uploads")
            .description("Total number of post uploads")
            .tag("type", "post")
            .register(meterRegistry);

        this.uploadFailureCounter = Counter.builder("media.upload.failures")
            .description("Total number of failed uploads")
            .register(meterRegistry);

        this.uploadDurationTimer = Timer.builder("media.upload.duration")
            .description("Upload processing duration")
            .register(meterRegistry);

        this.imageProcessingCounter = Counter.builder("media.image.processing")
            .description("Total number of images processed")
            .register(meterRegistry);

        this.thumbnailGenerationCounter = Counter.builder("media.thumbnail.generation")
            .description("Total number of thumbnails generated")
            .register(meterRegistry);
    }

    public void incrementReelUpload() {
        reelUploadCounter.increment();
    }

    public void incrementPostUpload() {
        postUploadCounter.increment();
    }

    public void incrementUploadFailure() {
        uploadFailureCounter.increment();
    }

    public Timer.Sample startUploadTimer() {
        return Timer.start();
    }

    public void recordUploadDuration(Timer.Sample sample) {
        sample.stop(uploadDurationTimer);
    }

    public void incrementImageProcessing() {
        imageProcessingCounter.increment();
    }

    public void incrementThumbnailGeneration() {
        thumbnailGenerationCounter.increment();
    }
}

