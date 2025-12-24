package com.pm.messagingservice.domain.message;

import com.pm.messagingservice.domain.conversation.ParticipantId;
import java.time.Instant;

/**
 * Value Object representing a message reaction
 */
public record Reaction(ParticipantId reactor, String emoji, Instant timestamp) {
    public Reaction {
        if (timestamp == null) {
            timestamp = Instant.now();
        }
    }

    public static Reaction create(ParticipantId reactor, String emoji) {
        return new Reaction(reactor, emoji, Instant.now());
    }

    // For compatibility with code using getters
    public ParticipantId getReactor() {
        return reactor;
    }

    public String getEmoji() {
        return emoji;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
