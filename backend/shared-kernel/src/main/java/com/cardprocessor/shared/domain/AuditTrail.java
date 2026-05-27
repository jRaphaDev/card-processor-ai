package com.cardprocessor.shared.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Value Object representing an immutable audit trail entry.
 * Every financial decision must produce an audit trail.
 */
public record AuditTrail(
        UUID trailId,
        String action,
        String entityType,
        String entityId,
        String performedBy,
        Instant performedAt,
        String detail
) {

    public AuditTrail {
        Objects.requireNonNull(trailId, "trailId must not be null");
        Objects.requireNonNull(action, "action must not be null");
        Objects.requireNonNull(entityType, "entityType must not be null");
        Objects.requireNonNull(entityId, "entityId must not be null");
        Objects.requireNonNull(performedBy, "performedBy must not be null");
        Objects.requireNonNull(performedAt, "performedAt must not be null");
    }

    public static AuditTrail create(String action, String entityType, String entityId,
                                     String performedBy, String detail) {
        return new AuditTrail(
                UUID.randomUUID(),
                action,
                entityType,
                entityId,
                performedBy,
                Instant.now(),
                detail
        );
    }
}
