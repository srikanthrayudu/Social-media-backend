package com.pm.messagingservice.domain.message;

import com.pm.messagingservice.domain.conversation.ParticipantId;
import java.time.Instant;

/**
 * Value Object representing a read receipt
 */
public record ReadReceipt(ParticipantId reader, Instant readAt) {
    public ReadReceipt {
        if (readAt == null) {
            readAt = Instant.now();
        }
    }

    public static ReadReceipt create(ParticipantId reader) {
        return new ReadReceipt(reader, Instant.now());
    }

    // For compatibility with code using getters
    public ParticipantId getReader() {
        return reader;
    }

    public Instant getReadAt() {
        return readAt;
    }
}
