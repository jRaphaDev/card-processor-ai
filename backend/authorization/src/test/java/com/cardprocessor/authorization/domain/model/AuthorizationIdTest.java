package com.cardprocessor.authorization.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthorizationIdTest {

    @Test
    void shouldGenerateUniqueId() {
        AuthorizationId id1 = AuthorizationId.generate();
        AuthorizationId id2 = AuthorizationId.generate();
        assertThat(id1).isNotEqualTo(id2);
    }

    @Test
    void shouldCreateFromUUID() {
        UUID uuid = UUID.randomUUID();
        AuthorizationId id = AuthorizationId.of(uuid);
        assertThat(id.value()).isEqualTo(uuid);
    }

    @Test
    void shouldCreateFromString() {
        String uuidStr = "550e8400-e29b-41d4-a716-446655440000";
        AuthorizationId id = AuthorizationId.of(uuidStr);
        assertThat(id.value()).isEqualTo(UUID.fromString(uuidStr));
    }

    @Test
    void shouldRejectNull() {
        assertThatThrownBy(() -> AuthorizationId.of((UUID) null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectInvalidString() {
        assertThatThrownBy(() -> AuthorizationId.of("not-a-uuid"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldBeEqualForSameValue() {
        UUID uuid = UUID.randomUUID();
        assertThat(AuthorizationId.of(uuid)).isEqualTo(AuthorizationId.of(uuid));
    }
}
