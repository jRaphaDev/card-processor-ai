package com.cardprocessor.authorization.domain.command;

import com.cardprocessor.authorization.domain.model.AccountId;
import com.cardprocessor.authorization.domain.model.CardId;
import com.cardprocessor.authorization.domain.model.MCC;
import com.cardprocessor.authorization.domain.model.MerchantId;
import com.cardprocessor.shared.domain.IdempotencyKey;
import com.cardprocessor.shared.domain.Money;

import java.time.Instant;
import java.util.Objects;

/**
 * Command to authorize a credit card transaction.
 * All fields are validated at construction time.
 */
public record AuthorizeTransactionCommand(
        CardId cardId,
        AccountId accountId,
        MerchantId merchantId,
        Money amount,
        MCC mcc,
        Instant transactionDateTime,
        IdempotencyKey idempotencyKey
) {

    public AuthorizeTransactionCommand {
        Objects.requireNonNull(cardId, "cardId must not be null");
        Objects.requireNonNull(accountId, "accountId must not be null");
        Objects.requireNonNull(merchantId, "merchantId must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(mcc, "mcc must not be null");
        Objects.requireNonNull(transactionDateTime, "transactionDateTime must not be null");
        Objects.requireNonNull(idempotencyKey, "idempotencyKey must not be null");

        if (!amount.isPositive()) {
            throw new IllegalArgumentException("transaction amount must be positive");
        }
    }
}
