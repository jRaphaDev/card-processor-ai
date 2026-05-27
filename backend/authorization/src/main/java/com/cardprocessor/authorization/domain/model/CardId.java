package com.cardprocessor.authorization.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object representing a card identifier.
 */
public record CardId(UUID value) {

    public CardId {
        Objects.requireNonNull(value, "card id must not be null");
    }

    public static CardId of(UUID value) {
        return new CardId(value);
    }

    public static CardId of(String value) {
        return new CardId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
