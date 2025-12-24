package com.pm.messagingservice.application.message;

import com.pm.messagingservice.domain.message.Message;
import com.pm.messagingservice.domain.message.MessageType;
import com.pm.messagingservice.domain.message.Reaction;
import com.pm.messagingservice.domain.message.ReadReceipt;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO for Message
 * Modernized to Java 25 Record
 */
public record MessageDTO(
                String id,
                String conversationId,
                String senderId,
                String content,
                MessageType type,
                String mediaUrl,
                Instant timestamp,
                List<ReadReceiptDTO> readReceipts,
                List<ReactionDTO> reactions,
                boolean encrypted,
                String replyToMessageId,
                boolean deleted) {
        public static MessageDTO fromDomain(Message message) {
                return new MessageDTO(
                                message.getId(),
                                message.getConversationId(),
                                message.getSender().value(),
                                message.getContent().value(),
                                message.getType(),
                                message.getMediaUrl(),
                                message.getTimestamp(),
                                message.getReadReceipts().stream()
                                                .map(MessageDTO::toReadReceiptDTO)
                                                .collect(Collectors.toList()),
                                message.getReactions().stream()
                                                .map(MessageDTO::toReactionDTO)
                                                .collect(Collectors.toList()),
                                message.isEncrypted(),
                                message.getReplyToMessageId(),
                                message.isDeleted());
        }

        private static ReadReceiptDTO toReadReceiptDTO(ReadReceipt receipt) {
                return new ReadReceiptDTO(
                                receipt.getReader().value(),
                                receipt.getReadAt());
        }

        private static ReactionDTO toReactionDTO(Reaction reaction) {
                return new ReactionDTO(
                                reaction.getReactor().value(),
                                reaction.getEmoji(),
                                reaction.getTimestamp());
        }

        public record ReadReceiptDTO(String readerId, Instant readAt) {
        }

        public record ReactionDTO(String reactorId, String emoji, Instant timestamp) {
        }
}
