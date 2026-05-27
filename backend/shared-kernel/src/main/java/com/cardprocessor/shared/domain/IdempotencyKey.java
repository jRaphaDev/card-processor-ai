package com.cardprocessor.shared.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object representing an idempotency key for financial operations.
 * Ensures that duplicate requests produce the same result.
 */
public record IdempotencyKey(String value) {

    public IdempotencyKey {
        Objects.requireNonNull(value, "idempotency key must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("idempotency key must not be blank");
        }
    }

    public static IdempotencyKey of(String value) {
        return new IdempotencyKey(value);
    }

    public static IdempotencyKey generate() {
        return new IdempotencyKey(UUID.randomUUID().toString());
    }
}
