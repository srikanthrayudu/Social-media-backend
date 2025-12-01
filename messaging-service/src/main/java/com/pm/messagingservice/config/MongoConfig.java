package com.pm.messagingservice.config;

import com.pm.messagingservice.domain.conversation.Conversation;
import com.pm.messagingservice.domain.message.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

/**
 * MongoDB Configuration
 * Creates indexes programmatically on application startup
 */
@Configuration
public class MongoConfig {

    private static final Logger log = LoggerFactory.getLogger(MongoConfig.class);

    private final MongoTemplate mongoTemplate;

    public MongoConfig(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initIndices() {
        try {
            log.info("Creating MongoDB indexes...");

            // Conversation indexes
            // Index for finding conversations by participant
            mongoTemplate.indexOps(Conversation.class)
                .createIndex(new Index()
                    .on("participants.value", Sort.Direction.ASC)
                    .named("idx_participants_value"));

            // Compound index for finding one-to-one conversations
            mongoTemplate.indexOps(Conversation.class)
                .createIndex(new Index()
                    .on("type", Sort.Direction.ASC)
                    .on("participants.value", Sort.Direction.ASC)
                    .named("idx_type_participants"));

            // Index for conversation creation time
            mongoTemplate.indexOps(Conversation.class)
                .createIndex(new Index()
                    .on("createdAt", Sort.Direction.DESC)
                    .named("idx_created_at"));

            // Message indexes
            // Primary index for getting messages in a conversation
            mongoTemplate.indexOps(Message.class)
                .createIndex(new Index()
                    .on("conversationId", Sort.Direction.ASC)
                    .on("timestamp", Sort.Direction.DESC)
                    .named("idx_conversation_timestamp"));

            // Index for finding messages by sender
            mongoTemplate.indexOps(Message.class)
                .createIndex(new Index()
                    .on("senderId", Sort.Direction.ASC)
                    .on("timestamp", Sort.Direction.DESC)
                    .named("idx_sender_timestamp"));

            // Index for deleted flag (for efficient filtering)
            mongoTemplate.indexOps(Message.class)
                .createIndex(new Index()
                    .on("deleted", Sort.Direction.ASC)
                    .named("idx_deleted"));

            // Index for read status queries
            mongoTemplate.indexOps(Message.class)
                .createIndex(new Index()
                    .on("conversationId", Sort.Direction.ASC)
                    .on("readBy", Sort.Direction.ASC)
                    .named("idx_conversation_readby"));

            log.info("✅ MongoDB indexes created successfully");

        } catch (Exception e) {
            log.error("❌ Failed to create MongoDB indexes: {}", e.getMessage(), e);
            // Don't fail the application, just log the error
        }
    }
}

