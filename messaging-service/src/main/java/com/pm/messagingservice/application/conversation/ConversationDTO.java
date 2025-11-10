package com.pm.messagingservice.application.conversation;

import com.pm.messagingservice.application.message.MessageDTO;
import com.pm.messagingservice.domain.conversation.Conversation;
import com.pm.messagingservice.domain.conversation.ConversationType;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO for Conversation
 * Part of Application Layer
 */
public class ConversationDTO {

    private String id;
    private ConversationType type;
    private List<String> participantIds;
    private String name;
    private String avatarUrl;
    private String creatorId;
    private MessageDTO lastMessage;
    private Instant createdAt;
    private Instant updatedAt;

    public ConversationDTO() {
    }

    // Getters and setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ConversationType getType() {
        return type;
    }

    public void setType(ConversationType type) {
        this.type = type;
    }

    public List<String> getParticipantIds() {
        return participantIds;
    }

    public void setParticipantIds(List<String> participantIds) {
        this.participantIds = participantIds;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }

    public MessageDTO getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(MessageDTO lastMessage) {
        this.lastMessage = lastMessage;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static ConversationDTO fromDomain(Conversation conversation) {
        ConversationDTO dto = new ConversationDTO();
        dto.id = conversation.getId();
        dto.type = conversation.getType();
        dto.participantIds = conversation.getParticipants().stream()
                .map(p -> p.getValue())
                .collect(Collectors.toList());
        dto.name = conversation.getName() != null ? conversation.getName().getValue() : null;
        dto.avatarUrl = conversation.getAvatarUrl();
        dto.creatorId = conversation.getCreator().getValue();
        dto.lastMessage = conversation.getLastMessage() != null ?
                MessageDTO.fromDomain(conversation.getLastMessage()) : null;
        dto.createdAt = conversation.getCreatedAt();
        dto.updatedAt = conversation.getUpdatedAt();
        return dto;
    }
}

