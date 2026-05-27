package com.cardprocessor.shared.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IdempotencyKeyTest {

    @Test
    void shouldCreateWithValidValue() {
        IdempotencyKey key = IdempotencyKey.of("txn-12345");
        assertThat(key.value()).isEqualTo("txn-12345");
    }

    @Test
    void shouldGenerateRandomKey() {
        IdempotencyKey key = IdempotencyKey.generate();
        assertThat(key.value()).isNotBlank();
    }

    @Test
    void shouldGenerateUniqueKeys() {
        IdempotencyKey key1 = IdempotencyKey.generate();
        IdempotencyKey key2 = IdempotencyKey.generate();
        assertThat(key1).isNotEqualTo(key2);
    }

    @Test
    void shouldRejectNullValue() {
        assertThatThrownBy(() -> IdempotencyKey.of(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectBlankValue() {
        assertThatThrownBy(() -> IdempotencyKey.of("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("blank");
    }

    @Test
    void shouldBeEqualForSameValue() {
        IdempotencyKey a = IdempotencyKey.of("key-1");
        IdempotencyKey b = IdempotencyKey.of("key-1");
        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }
}
