package com.pm.messagingservice.domain.conversation;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Conversation aggregate
 * Part of Domain Layer - defines contract without implementation details
 */
public interface ConversationRepository {

    Conversation save(Conversation conversation);

    Optional<Conversation> findById(String id);

    List<Conversation> findByParticipant(ParticipantId participantId);

    Optional<Conversation> findOneToOneConversation(ParticipantId participant1, ParticipantId participant2);

    void delete(Conversation conversation);

    boolean existsById(String id);
}

