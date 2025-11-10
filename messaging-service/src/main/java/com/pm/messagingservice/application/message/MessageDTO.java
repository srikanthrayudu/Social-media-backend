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
 */
public class MessageDTO {

    private String id;
    private String conversationId;
    private String senderId;
    private String content;
    private MessageType type;
    private String mediaUrl;
    private Instant timestamp;
    private List<ReadReceiptDTO> readReceipts;
    private List<ReactionDTO> reactions;
    private boolean encrypted;
    private String replyToMessageId;
    private boolean deleted;

    public MessageDTO() {
    }

    // Getters and setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    public String getMediaUrl() {
        return mediaUrl;
    }

    public void setMediaUrl(String mediaUrl) {
        this.mediaUrl = mediaUrl;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public List<ReadReceiptDTO> getReadReceipts() {
        return readReceipts;
    }

    public void setReadReceipts(List<ReadReceiptDTO> readReceipts) {
        this.readReceipts = readReceipts;
    }

    public List<ReactionDTO> getReactions() {
        return reactions;
    }

    public void setReactions(List<ReactionDTO> reactions) {
        this.reactions = reactions;
    }

    public boolean isEncrypted() {
        return encrypted;
    }

    public void setEncrypted(boolean encrypted) {
        this.encrypted = encrypted;
    }

    public String getReplyToMessageId() {
        return replyToMessageId;
    }

    public void setReplyToMessageId(String replyToMessageId) {
        this.replyToMessageId = replyToMessageId;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public static MessageDTO fromDomain(Message message) {
        MessageDTO dto = new MessageDTO();
        dto.id = message.getId();
        dto.conversationId = message.getConversationId();
        dto.senderId = message.getSender().getValue();
        dto.content = message.getContent().getValue();
        dto.type = message.getType();
        dto.mediaUrl = message.getMediaUrl();
        dto.timestamp = message.getTimestamp();
        dto.readReceipts = message.getReadReceipts().stream()
                .map(MessageDTO::toReadReceiptDTO)
                .collect(Collectors.toList());
        dto.reactions = message.getReactions().stream()
                .map(MessageDTO::toReactionDTO)
                .collect(Collectors.toList());
        dto.encrypted = message.isEncrypted();
        dto.replyToMessageId = message.getReplyToMessageId();
        dto.deleted = message.isDeleted();
        return dto;
    }

    private static ReadReceiptDTO toReadReceiptDTO(ReadReceipt receipt) {
        ReadReceiptDTO dto = new ReadReceiptDTO();
        dto.readerId = receipt.getReader().getValue();
        dto.readAt = receipt.getReadAt();
        return dto;
    }

    private static ReactionDTO toReactionDTO(Reaction reaction) {
        ReactionDTO dto = new ReactionDTO();
        dto.reactorId = reaction.getReactor().getValue();
        dto.emoji = reaction.getEmoji();
        dto.timestamp = reaction.getTimestamp();
        return dto;
    }

    public static class ReadReceiptDTO {
        private String readerId;
        private Instant readAt;

        public ReadReceiptDTO() {
        }

        public String getReaderId() {
            return readerId;
        }

        public void setReaderId(String readerId) {
            this.readerId = readerId;
        }

        public Instant getReadAt() {
            return readAt;
        }

        public void setReadAt(Instant readAt) {
            this.readAt = readAt;
        }
    }

    public static class ReactionDTO {
        private String reactorId;
        private String emoji;
        private Instant timestamp;

        public ReactionDTO() {
        }

        public String getReactorId() {
            return reactorId;
        }

        public void setReactorId(String reactorId) {
            this.reactorId = reactorId;
        }

        public String getEmoji() {
            return emoji;
        }

        public void setEmoji(String emoji) {
            this.emoji = emoji;
        }

        public Instant getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(Instant timestamp) {
            this.timestamp = timestamp;
        }
    }
}

