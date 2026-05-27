package com.cardprocessor.authorization.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object representing a customer account identifier.
 */
public record AccountId(UUID value) {

    public AccountId {
        Objects.requireNonNull(value, "account id must not be null");
    }

    public static AccountId of(UUID value) {
        return new AccountId(value);
    }

    public static AccountId of(String value) {
        return new AccountId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
