package com.pm.messagingservice.infrastructure.persistence;

import com.pm.messagingservice.domain.message.Message;
import com.pm.messagingservice.domain.message.MessageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of MessageRepository using MongoDB
 */
@Repository
public class MessageRepositoryImpl implements MessageRepository {

    private final MessageMongoRepository mongoRepository;

    public MessageRepositoryImpl(MessageMongoRepository mongoRepository) {
        this.mongoRepository = mongoRepository;
    }

    @Override
    public Message save(Message message) {
        return mongoRepository.save(message);
    }

    @Override
    public Optional<Message> findById(String id) {
        return mongoRepository.findById(id);
    }

    @Override
    public Page<Message> findByConversationId(String conversationId, Pageable pageable) {
        return mongoRepository.findByConversationIdOrderByTimestampDesc(conversationId, pageable);
    }

    @Override
    public List<Message> findByConversationIdAfter(String conversationId, Instant timestamp) {
        return mongoRepository.findByConversationIdAndTimestampAfterOrderByTimestampAsc(conversationId, timestamp);
    }

    @Override
    public void deleteByConversationId(String conversationId) {
        mongoRepository.deleteByConversationId(conversationId);
    }

    @Override
    public long countByConversationId(String conversationId) {
        return mongoRepository.countByConversationIdAndDeletedFalse(conversationId);
    }
}

