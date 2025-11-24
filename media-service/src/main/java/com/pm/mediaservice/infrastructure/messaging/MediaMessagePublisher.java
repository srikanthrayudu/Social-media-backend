package com.pm.mediaservice.infrastructure.messaging;

import com.pm.mediaservice.application.dto.MediaProcessedMessage;
import com.pm.mediaservice.application.dto.VideoProcessingMessage;
import com.pm.mediaservice.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

/**
 * Service for publishing messages to RabbitMQ
 */
@Service
public class MediaMessagePublisher {

    private static final Logger log = LoggerFactory.getLogger(MediaMessagePublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public MediaMessagePublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Publish video processing message to queue
     */
    public void publishVideoProcessingMessage(VideoProcessingMessage message) {
        try {
            log.info("Publishing video processing message for reelId: {}", message.getReelId());
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.MEDIA_EXCHANGE,
                    RabbitMQConfig.VIDEO_PROCESSING_ROUTING_KEY,
                    message
            );
            log.info("Successfully published video processing message for reelId: {}", message.getReelId());
        } catch (Exception e) {
            log.error("Failed to publish video processing message for reelId: {}", message.getReelId(), e);
            throw new RuntimeException("Failed to publish video processing message", e);
        }
    }

    /**
     * Publish thumbnail generation message to queue
     */
    public void publishThumbnailGenerationMessage(VideoProcessingMessage message) {
        try {
            log.info("Publishing thumbnail generation message for reelId: {}", message.getReelId());
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.MEDIA_EXCHANGE,
                    RabbitMQConfig.THUMBNAIL_ROUTING_KEY,
                    message
            );
            log.info("Successfully published thumbnail generation message for reelId: {}", message.getReelId());
        } catch (Exception e) {
            log.error("Failed to publish thumbnail generation message for reelId: {}", message.getReelId(), e);
            throw new RuntimeException("Failed to publish thumbnail generation message", e);
        }
    }

    /**
     * Publish media processed event (notify ml-model and feed-service)
     */
    public void publishMediaProcessedEvent(MediaProcessedMessage message) {
        try {
            log.info("Publishing media processed event for reelId: {} with status: {}",
                    message.getReelId(), message.getStatus());
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.MEDIA_EXCHANGE,
                    RabbitMQConfig.MEDIA_PROCESSED_ROUTING_KEY,
                    message
            );
            log.info("Successfully published media processed event for reelId: {}", message.getReelId());
        } catch (Exception e) {
            log.error("Failed to publish media processed event for reelId: {}", message.getReelId(), e);
            // Don't throw exception here - processing already completed
            // Just log the error
        }
    }
}

