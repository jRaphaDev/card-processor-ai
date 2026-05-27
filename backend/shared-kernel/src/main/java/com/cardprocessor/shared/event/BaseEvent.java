package com.cardprocessor.shared.event;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Base class for all domain events. Immutable.
 * Every event has a unique ID, type, version, and timestamp.
 */
public abstract class BaseEvent {

    private final UUID eventId;
    private final String eventType;
    private final int version;
    private final Instant occurredAt;

    protected BaseEvent(String eventType, int version) {
        this.eventId = UUID.randomUUID();
        this.eventType = Objects.requireNonNull(eventType, "eventType must not be null");
        this.version = version;
        this.occurredAt = Instant.now();
    }

    protected BaseEvent(UUID eventId, String eventType, int version, Instant occurredAt) {
        this.eventId = Objects.requireNonNull(eventId, "eventId must not be null");
        this.eventType = Objects.requireNonNull(eventType, "eventType must not be null");
        this.version = version;
        this.occurredAt = Objects.requireNonNull(occurredAt, "occurredAt must not be null");
    }

    public UUID getEventId() {
        return eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public int getVersion() {
        return version;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BaseEvent that)) return false;
        return eventId.equals(that.eventId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eventId);
    }

    @Override
    public String toString() {
        return eventType + "[id=" + eventId + ", v=" + version + ", at=" + occurredAt + "]";
    }
}
