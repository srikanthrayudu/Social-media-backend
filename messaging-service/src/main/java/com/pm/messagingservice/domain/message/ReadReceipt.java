package com.pm.messagingservice.domain.message;

import com.pm.messagingservice.domain.conversation.ParticipantId;

import java.time.Instant;

/**
 * Value Object representing a read receipt
 */
public class ReadReceipt {
    private ParticipantId reader;
    private Instant readAt;

    public ReadReceipt() {
    }

    public ReadReceipt(ParticipantId reader, Instant readAt) {
        this.reader = reader;
        this.readAt = readAt;
    }

    public static ReadReceipt create(ParticipantId reader) {
        return new ReadReceipt(reader, Instant.now());
    }

    public ParticipantId getReader() {
        return reader;
    }

    public void setReader(ParticipantId reader) {
        this.reader = reader;
    }

    public Instant getReadAt() {
        return readAt;
    }

    public void setReadAt(Instant readAt) {
        this.readAt = readAt;
    }
}

