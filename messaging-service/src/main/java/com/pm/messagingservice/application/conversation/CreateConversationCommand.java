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
public record CreateConversationCommand(
        // creatorId is set server-side from the authenticated X-User-Id header
        String creatorId,

        @NotNull(message = "Conversation type is required") ConversationType type,

        @NotEmpty(message = "At least one participant is required") @Size(max = 100, message = "Maximum 100 participants allowed") List<String> participantIds,

        @Size(max = 100, message = "Name cannot exceed 100 characters") String name,

        String avatarUrl) {
    public CreateConversationCommand withCreatorId(String creatorId) {
        return new CreateConversationCommand(creatorId, type, participantIds, name, avatarUrl);
    }

    // For compatibility with setters if any (though records are immutable)
    // and for Jackson if it needs them (though usually not for records with
    // @JsonCreator or standard record behavior)
}
