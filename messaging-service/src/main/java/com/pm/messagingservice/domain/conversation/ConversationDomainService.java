package com.pm.messagingservice.domain.conversation;

import com.pm.messagingservice.domain.message.Message;
import io.micrometer.observation.annotation.Observed;
import org.springframework.stereotype.Service;

/**
 * Domain Service for Conversation business logic
 * Contains logic that doesn't naturally fit in a single aggregate
 */
@Service
@Observed(name = "conversation.domain.service")
public class ConversationDomainService {

    private final ConversationRepository conversationRepository;

    public ConversationDomainService(ConversationRepository conversationRepository) {
        this.conversationRepository = conversationRepository;
    }

    /**
     * Check if a one-to-one conversation already exists between two participants
     */
    public boolean oneToOneConversationExists(ParticipantId participant1, ParticipantId participant2) {
        return conversationRepository
                .findOneToOneConversation(participant1, participant2)
                .isPresent();
    }

    /**
     * Get or create a one-to-one conversation
     */
    public Conversation getOrCreateOneToOneConversation(ParticipantId creator, ParticipantId otherParticipant) {
        return conversationRepository
                .findOneToOneConversation(creator, otherParticipant)
                .orElseGet(() -> {
                    Conversation conversation = Conversation.createOneToOne(creator, otherParticipant);
                    return conversationRepository.save(conversation);
                });
    }

    /**
     * Update conversation's last message
     */
    public void updateLastMessage(Conversation conversation, Message message) {
        conversation.updateLastMessage(message);
        conversationRepository.save(conversation);
    }

    /**
     * Validate participant can perform action
     */
    public void validateParticipantAccess(Conversation conversation, ParticipantId participantId) {
        if (!conversation.isParticipant(participantId)) {
            throw new IllegalArgumentException("User is not a participant in this conversation");
        }
    }

    /**
     * Validate participant can modify conversation
     */
    public void validateParticipantCanModify(Conversation conversation, ParticipantId participantId) {
        if (!conversation.canModify(participantId)) {
            throw new IllegalArgumentException("User is not authorized to modify this conversation");
        }
    }
}

