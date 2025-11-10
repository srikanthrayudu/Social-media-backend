package com.pm.messagingservice.infrastructure.persistence;

import com.pm.messagingservice.domain.conversation.Conversation;
import com.pm.messagingservice.domain.conversation.ConversationRepository;
import com.pm.messagingservice.domain.conversation.ParticipantId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of ConversationRepository using MongoDB
 * Infrastructure Layer - Adapter pattern
 */
@Repository
public class ConversationRepositoryImpl implements ConversationRepository {

    private final ConversationMongoRepository mongoRepository;

    public ConversationRepositoryImpl(ConversationMongoRepository mongoRepository) {
        this.mongoRepository = mongoRepository;
    }

    @Override
    public Conversation save(Conversation conversation) {
        return mongoRepository.save(conversation);
    }

    @Override
    public Optional<Conversation> findById(String id) {
        return mongoRepository.findById(id);
    }

    @Override
    public List<Conversation> findByParticipant(ParticipantId participantId) {
        return mongoRepository.findByParticipantValue(participantId.getValue());
    }

    @Override
    public Optional<Conversation> findOneToOneConversation(ParticipantId participant1, ParticipantId participant2) {
        return mongoRepository.findOneToOneByParticipantValues(
                participant1.getValue(),
                participant2.getValue()
        );
    }

    @Override
    public void delete(Conversation conversation) {
        mongoRepository.delete(conversation);
    }

    @Override
    public boolean existsById(String id) {
        return mongoRepository.existsById(id);
    }
}

