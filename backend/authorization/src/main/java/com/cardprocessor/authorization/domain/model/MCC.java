package com.cardprocessor.authorization.domain.model;

import java.util.Objects;

/**
 * Value Object representing a Merchant Category Code.
 * MCC is a 4-digit code classifying the merchant's business type.
 */
public record MCC(String value) {

    public MCC {
        Objects.requireNonNull(value, "MCC must not be null");
        if (!value.matches("\\d{4}")) {
            throw new IllegalArgumentException("MCC must be a 4-digit code, got: " + value);
        }
    }

    public static MCC of(String value) {
        return new MCC(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
