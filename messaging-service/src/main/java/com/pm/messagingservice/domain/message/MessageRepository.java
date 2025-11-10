package com.pm.messagingservice.domain.message;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Message aggregate
 * Part of Domain Layer
 */
public interface MessageRepository {

    Message save(Message message);

    Optional<Message> findById(String id);

    Page<Message> findByConversationId(String conversationId, Pageable pageable);

    List<Message> findByConversationIdAfter(String conversationId, Instant timestamp);

    void deleteByConversationId(String conversationId);

    long countByConversationId(String conversationId);
}

