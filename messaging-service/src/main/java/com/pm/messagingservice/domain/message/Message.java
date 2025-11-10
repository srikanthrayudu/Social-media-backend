package com.pm.messagingservice.domain.message;

import com.pm.messagingservice.domain.conversation.ParticipantId;
import com.pm.messagingservice.domain.shared.Entity;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Message Entity (part of Message aggregate)
 */
@Document(collection = "messages")
public class Message extends Entity {

    @Id
    private String id;

    @Indexed
    private String conversationId;

    private ParticipantId sender;

    private MessageContent content;

    private MessageType type;

    private String mediaUrl;

    private Instant timestamp;

    private List<ReadReceipt> readReceipts;

    private List<Reaction> reactions;

    private boolean encrypted;

    private String replyToMessageId;

    private boolean deleted;

    // Private constructor
    protected Message() {
        this.readReceipts = new ArrayList<>();
        this.reactions = new ArrayList<>();
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getConversationId() {
        return conversationId;
    }

    public ParticipantId getSender() {
        return sender;
    }

    public MessageContent getContent() {
        return content;
    }

    public MessageType getType() {
        return type;
    }

    public String getMediaUrl() {
        return mediaUrl;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public List<ReadReceipt> getReadReceipts() {
        return readReceipts;
    }

    public List<Reaction> getReactions() {
        return reactions;
    }

    public boolean isEncrypted() {
        return encrypted;
    }

    public String getReplyToMessageId() {
        return replyToMessageId;
    }

    public boolean isDeleted() {
        return deleted;
    }

    // Factory method
    public static Message create(String conversationId, ParticipantId sender,
                                MessageContent content, MessageType type, String mediaUrl, boolean encrypted) {
        Message message = new Message();
        message.conversationId = conversationId;
        message.sender = sender;
        message.content = content;
        message.type = type;
        message.mediaUrl = mediaUrl;
        message.encrypted = encrypted;
        message.timestamp = Instant.now();
        message.deleted = false;

        // Sender automatically reads their own message
        message.addReadReceipt(sender);

        return message;
    }

    // Business logic methods
    public void addReadReceipt(ParticipantId reader) {
        // Remove existing receipt from this reader
        readReceipts.removeIf(r -> r.getReader().equals(reader));

        // Add new receipt
        readReceipts.add(ReadReceipt.create(reader));
    }

    public void addReaction(ParticipantId reactor, String emoji) {
        if (emoji == null || emoji.isBlank()) {
            throw new IllegalArgumentException("Emoji cannot be null or empty");
        }

        // Remove existing reaction from this user
        reactions.removeIf(r -> r.getReactor().equals(reactor));

        // Add new reaction
        reactions.add(Reaction.create(reactor, emoji));
    }

    public void removeReaction(ParticipantId reactor) {
        reactions.removeIf(r -> r.getReactor().equals(reactor));
    }

    public void markAsDeleted() {
        this.deleted = true;
        this.content = MessageContent.of("[This message has been deleted]");
    }

    public boolean isReadBy(ParticipantId participant) {
        return readReceipts.stream()
                .anyMatch(r -> r.getReader().equals(participant));
    }

    public boolean canBeDeletedBy(ParticipantId participant) {
        return sender.equals(participant);
    }

    public void setReplyTo(String messageId) {
        this.replyToMessageId = messageId;
    }
}

