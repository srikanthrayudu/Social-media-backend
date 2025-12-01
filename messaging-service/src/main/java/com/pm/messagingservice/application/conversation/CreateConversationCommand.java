package com.pm.messagingservice.application.conversation;

import com.pm.messagingservice.domain.conversation.ConversationType;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Command for creating a conversation
 * Part of Application Layer
 */
public class CreateConversationCommand {

    // creatorId is set server-side from the authenticated X-User-Id header
    // and should not be required in the client request body.
    private String creatorId;

    @NotNull(message = "Conversation type is required")
    private ConversationType type;

    @NotEmpty(message = "At least one participant is required")
    @Size(max = 100, message = "Maximum 100 participants allowed")
    private List<String> participantIds;

    @Size(max = 100, message = "Name cannot exceed 100 characters")
    private String name;

    private String avatarUrl;

    public CreateConversationCommand() {
    }

    public CreateConversationCommand(String creatorId, ConversationType type, List<String> participantIds, String name, String avatarUrl) {
        this.creatorId = creatorId;
        this.type = type;
        this.participantIds = participantIds;
        this.name = name;
        this.avatarUrl = avatarUrl;
    }

    // Getters and setters
    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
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
}
