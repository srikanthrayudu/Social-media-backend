package com.pm.messagingservice.application.conversation;

import com.pm.messagingservice.domain.conversation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Application Service (Use Case) for Conversation operations
 * Orchestrates domain objects and repositories
 */
@Service
@Transactional
public class ConversationApplicationService {

    private static final Logger log = LoggerFactory.getLogger(ConversationApplicationService.class);

    private final ConversationRepository conversationRepository;
    private final ConversationDomainService conversationDomainService;

    public ConversationApplicationService(ConversationRepository conversationRepository,
                                         ConversationDomainService conversationDomainService) {
        this.conversationRepository = conversationRepository;
        this.conversationDomainService = conversationDomainService;
    }

    public ConversationDTO createConversation(CreateConversationCommand command) {
        log.info("Creating conversation: type={}, creator={}", command.getType(), command.getCreatorId());

        ParticipantId creator = ParticipantId.of(command.getCreatorId());

        Conversation conversation;

        if (command.getType() == ConversationType.ONE_TO_ONE) {
            if (command.getParticipantIds().size() != 1) {
                throw new IllegalArgumentException("One-to-one conversation must have exactly 1 other participant");
            }

            ParticipantId otherParticipant = ParticipantId.of(command.getParticipantIds().get(0));

            // Check if conversation already exists
            var existing = conversationRepository.findOneToOneConversation(creator, otherParticipant);
            if (existing.isPresent()) {
                log.info("One-to-one conversation already exists");
                return ConversationDTO.fromDomain(existing.get());
            }

            conversation = Conversation.createOneToOne(creator, otherParticipant);
        } else {
            // GROUP conversation
            List<ParticipantId> participants = command.getParticipantIds().stream()
                    .map(ParticipantId::of)
                    .collect(Collectors.toList());

            ConversationName name = ConversationName.of(command.getName());
            conversation = Conversation.createGroup(creator, participants, name, command.getAvatarUrl());
        }

        Conversation saved = conversationRepository.save(conversation);
        log.info("Conversation created with id: {}", saved.getId());

        return ConversationDTO.fromDomain(saved);
    }

    public List<ConversationDTO> getUserConversations(String userId) {
        log.info("Fetching conversations for user: {}", userId);

        ParticipantId participantId = ParticipantId.of(userId);
        List<Conversation> conversations = conversationRepository.findByParticipant(participantId);

        return conversations.stream()
                .map(ConversationDTO::fromDomain)
                .collect(Collectors.toList());
    }

    public ConversationDTO getConversation(String conversationId, String userId) {
        log.info("Fetching conversation: {} for user: {}", conversationId, userId);

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found: " + conversationId));

        ParticipantId participantId = ParticipantId.of(userId);
        conversationDomainService.validateParticipantAccess(conversation, participantId);

        return ConversationDTO.fromDomain(conversation);
    }

    public void addParticipant(String conversationId, String userId, String newParticipantId) {
        log.info("Adding participant {} to conversation {}", newParticipantId, conversationId);

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

        ParticipantId requester = ParticipantId.of(userId);
        conversationDomainService.validateParticipantCanModify(conversation, requester);

        ParticipantId newParticipant = ParticipantId.of(newParticipantId);
        conversation.addParticipant(newParticipant);

        conversationRepository.save(conversation);
        log.info("Participant added successfully");
    }

    public void removeParticipant(String conversationId, String userId, String participantToRemoveId) {
        log.info("Removing participant {} from conversation {}", participantToRemoveId, conversationId);

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

        ParticipantId requester = ParticipantId.of(userId);
        ParticipantId participantToRemove = ParticipantId.of(participantToRemoveId);

        // User can remove themselves or creator can remove others
        if (!requester.equals(participantToRemove)) {
            conversationDomainService.validateParticipantCanModify(conversation, requester);
        }

        conversation.removeParticipant(participantToRemove);
        conversationRepository.save(conversation);
        log.info("Participant removed successfully");
    }

    public void deleteConversation(String conversationId, String userId) {
        log.info("Deleting conversation: {} by user: {}", conversationId, userId);

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

        ParticipantId requester = ParticipantId.of(userId);
        conversationDomainService.validateParticipantCanModify(conversation, requester);

        conversationRepository.delete(conversation);
        log.info("Conversation deleted successfully");
    }
}

