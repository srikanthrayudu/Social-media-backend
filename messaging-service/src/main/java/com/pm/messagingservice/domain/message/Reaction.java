package com.pm.messagingservice.domain.message;

import com.pm.messagingservice.domain.conversation.ParticipantId;

import java.time.Instant;

/**
 * Value Object representing a message reaction
 */
public class Reaction {
    private ParticipantId reactor;
    private String emoji;
    private Instant timestamp;

    public Reaction() {
    }

    public Reaction(ParticipantId reactor, String emoji, Instant timestamp) {
        this.reactor = reactor;
        this.emoji = emoji;
        this.timestamp = timestamp;
    }

    public static Reaction create(ParticipantId reactor, String emoji) {
        return new Reaction(reactor, emoji, Instant.now());
    }

    public ParticipantId getReactor() {
        return reactor;
    }

    public void setReactor(ParticipantId reactor) {
        this.reactor = reactor;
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

