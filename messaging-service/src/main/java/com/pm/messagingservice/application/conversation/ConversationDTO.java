package com.pm.messagingservice.application.conversation;

import com.pm.messagingservice.application.message.MessageDTO;
import com.pm.messagingservice.domain.conversation.Conversation;
import com.pm.messagingservice.domain.conversation.ConversationType;
import com.pm.messagingservice.infrastructure.external.UserDTO;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * DTO for Conversation
 * Part of Application Layer
 * Modernized to Java 25 Record
 */
public record ConversationDTO(
                String id,
                ConversationType type,
                List<String> participantIds,
                String name,
                String avatarUrl,
                String creatorId,
                MessageDTO lastMessage,
                Instant createdAt,
                Instant updatedAt,
                // Enrichment fields
                Map<String, UserDTO> participants,
                String displayName,
                String displayPicture) {
        public static ConversationDTO fromDomain(Conversation conversation) {
                return new ConversationDTO(
                                conversation.getId(),
                                conversation.getType(),
                                conversation.getParticipants().stream()
                                                .map(p -> p.value())
                                                .collect(Collectors.toList()),
                                conversation.getName() != null ? conversation.getName().value() : null,
                                conversation.getAvatarUrl(),
                                conversation.getCreator().value(),
                                conversation.getLastMessage() != null
                                                ? MessageDTO.fromDomain(conversation.getLastMessage())
                                                : null,
                                conversation.getCreatedAt(),
                                conversation.getUpdatedAt(),
                                null, // participants
                                null, // displayName
                                null // displayPicture
                );
        }

        // Helper for creating enriched DTO
        public ConversationDTO withEnrichment(Map<String, UserDTO> participants, String displayName,
                        String displayPicture) {
                return new ConversationDTO(
                                id, type, participantIds, name, avatarUrl, creatorId,
                                lastMessage, createdAt, updatedAt, participants, displayName, displayPicture);
        }
}
