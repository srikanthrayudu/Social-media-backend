package com.pm.messagingservice.application.message;

import com.pm.messagingservice.domain.message.MessageType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Command for sending a message
 */
public record SendMessageCommand(
        @NotBlank(message = "Conversation ID is required") String conversationId,

        @NotBlank(message = "Sender ID is required") String senderId,

        @NotBlank(message = "Content is required") String content,

        @NotNull(message = "Message type is required") MessageType type,

        String mediaUrl,

        boolean encrypted,

        String replyToMessageId) {
    public SendMessageCommand withConversationAndSender(String conversationId, String senderId) {
        return new SendMessageCommand(conversationId, senderId, content, type, mediaUrl, encrypted, replyToMessageId);
    }
}
