package com.cardprocessor.authorization.domain.model;

/**
 * Enum representing reasons for declining an authorization.
 */
public enum DeclineReason {
    INSUFFICIENT_LIMIT,
    CARD_INACTIVE,
    ACCOUNT_INACTIVE,
    FRAUD_SUSPECTED,
    DUPLICATE_TRANSACTION
}
