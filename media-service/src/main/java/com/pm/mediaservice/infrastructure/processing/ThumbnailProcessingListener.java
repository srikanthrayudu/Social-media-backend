package com.pm.mediaservice.infrastructure.processing;

import com.pm.mediaservice.application.dto.VideoProcessingMessage;
import com.pm.mediaservice.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listener for thumbnail generation messages
 * Handles async thumbnail extraction from videos
 */
@Component
public class ThumbnailProcessingListener {

    private static final Logger log = LoggerFactory.getLogger(ThumbnailProcessingListener.class);

    /**
     * Generate thumbnail asynchronously
     * In production, this would:
     * 1. Download video from S3
     * 2. Extract frame at specific timestamp (e.g., 2 seconds in)
     * 3. Resize to thumbnail dimensions
     * 4. Upload thumbnail to S3
     * 5. Update database with thumbnail URL
     */
    @RabbitListener(queues = RabbitMQConfig.THUMBNAIL_GENERATION_QUEUE)
    public void handleThumbnailGeneration(VideoProcessingMessage message) {
        log.info("Received thumbnail generation message: {}", message);

        try {
            // Simulate thumbnail generation
            log.info("Starting thumbnail generation for reelId: {}", message.getReelId());

            // TODO: Implement actual thumbnail generation logic
            // - FFmpeg frame extraction
            // - Image resizing (640x360 or configured size)
            // - Upload to S3/MinIO
            // - Update reel record with thumbnail URL

            Thread.sleep(1000); // Simulate processing time

            log.info("Completed thumbnail generation for reelId: {}", message.getReelId());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Thumbnail generation interrupted for reelId: {}", message.getReelId(), e);
        } catch (Exception e) {
            log.error("Failed to generate thumbnail for reelId: {}", message.getReelId(), e);
            // TODO: Push to DLQ or retry
        }
    }
}

