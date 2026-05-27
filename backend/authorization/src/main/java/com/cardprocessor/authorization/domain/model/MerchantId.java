package com.cardprocessor.authorization.domain.model;

import java.util.Objects;

/**
 * Value Object representing a merchant identifier.
 */
public record MerchantId(String value) {

    public MerchantId {
        Objects.requireNonNull(value, "merchant id must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("merchant id must not be blank");
        }
    }

    public static MerchantId of(String value) {
        return new MerchantId(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
