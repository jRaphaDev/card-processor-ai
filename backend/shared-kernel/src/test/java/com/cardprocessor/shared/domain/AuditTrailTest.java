package com.cardprocessor.shared.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuditTrailTest {

    @Test
    void shouldCreateAuditTrailEntry() {
        AuditTrail trail = AuditTrail.create(
                "AUTHORIZE",
                "Authorization",
                "auth-123",
                "system",
                "Transaction authorized successfully"
        );

        assertThat(trail.trailId()).isNotNull();
        assertThat(trail.action()).isEqualTo("AUTHORIZE");
        assertThat(trail.entityType()).isEqualTo("Authorization");
        assertThat(trail.entityId()).isEqualTo("auth-123");
        assertThat(trail.performedBy()).isEqualTo("system");
        assertThat(trail.performedAt()).isNotNull();
        assertThat(trail.detail()).isEqualTo("Transaction authorized successfully");
    }

    @Test
    void shouldAllowNullDetail() {
        AuditTrail trail = AuditTrail.create(
                "DECLINE", "Authorization", "auth-456", "system", null
        );
        assertThat(trail.detail()).isNull();
    }

    @Test
    void shouldRejectNullAction() {
        assertThatThrownBy(() -> AuditTrail.create(
                null, "Authorization", "auth-123", "system", "detail"
        )).isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullEntityType() {
        assertThatThrownBy(() -> AuditTrail.create(
                "AUTHORIZE", null, "auth-123", "system", "detail"
        )).isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullPerformedBy() {
        assertThatThrownBy(() -> AuditTrail.create(
                "AUTHORIZE", "Authorization", "auth-123", null, "detail"
        )).isInstanceOf(NullPointerException.class);
    }
}
