package com.cardprocessor.authorization.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object representing a unique authorization identifier.
 */
public record AuthorizationId(UUID value) {

    public AuthorizationId {
        Objects.requireNonNull(value, "authorization id must not be null");
    }

    public static AuthorizationId generate() {
        return new AuthorizationId(UUID.randomUUID());
    }

    public static AuthorizationId of(UUID value) {
        return new AuthorizationId(value);
    }

    public static AuthorizationId of(String value) {
        return new AuthorizationId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
