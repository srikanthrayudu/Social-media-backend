package com.pm.messagingservice.infrastructure.persistence;

import com.pm.messagingservice.domain.message.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;

/**
 * Spring Data MongoDB Repository for Message
 */
public interface MessageMongoRepository extends MongoRepository<Message, String> {

    Page<Message> findByConversationIdOrderByTimestampDesc(String conversationId, Pageable pageable);

    List<Message> findByConversationIdAndTimestampAfterOrderByTimestampAsc(String conversationId, Instant timestamp);

    void deleteByConversationId(String conversationId);

    long countByConversationIdAndDeletedFalse(String conversationId);
}

