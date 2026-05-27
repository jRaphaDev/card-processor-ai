package com.cardprocessor.authorization.domain.command;

import com.cardprocessor.authorization.domain.model.AccountId;
import com.cardprocessor.authorization.domain.model.CardId;
import com.cardprocessor.authorization.domain.model.MCC;
import com.cardprocessor.authorization.domain.model.MerchantId;
import com.cardprocessor.shared.domain.IdempotencyKey;
import com.cardprocessor.shared.domain.Money;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthorizeTransactionCommandTest {

    @Test
    void shouldCreateValidCommand() {
        var command = new AuthorizeTransactionCommand(
                CardId.of(UUID.randomUUID()),
                AccountId.of(UUID.randomUUID()),
                MerchantId.of("MERCHANT-001"),
                Money.of("100.00", "BRL"),
                MCC.of("5411"),
                Instant.now(),
                IdempotencyKey.generate()
        );

        assertThat(command.cardId()).isNotNull();
        assertThat(command.amount().isPositive()).isTrue();
    }

    @Test
    void shouldRejectZeroAmount() {
        assertThatThrownBy(() -> new AuthorizeTransactionCommand(
                CardId.of(UUID.randomUUID()),
                AccountId.of(UUID.randomUUID()),
                MerchantId.of("MERCHANT-001"),
                Money.zero("BRL"),
                MCC.of("5411"),
                Instant.now(),
                IdempotencyKey.generate()
        )).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");
    }

    @Test
    void shouldRejectNegativeAmount() {
        assertThatThrownBy(() -> new AuthorizeTransactionCommand(
                CardId.of(UUID.randomUUID()),
                AccountId.of(UUID.randomUUID()),
                MerchantId.of("MERCHANT-001"),
                Money.of("-10.00", "BRL"),
                MCC.of("5411"),
                Instant.now(),
                IdempotencyKey.generate()
        )).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");
    }

    @Test
    void shouldRejectNullCardId() {
        assertThatThrownBy(() -> new AuthorizeTransactionCommand(
                null,
                AccountId.of(UUID.randomUUID()),
                MerchantId.of("MERCHANT-001"),
                Money.of("100.00", "BRL"),
                MCC.of("5411"),
                Instant.now(),
                IdempotencyKey.generate()
        )).isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullIdempotencyKey() {
        assertThatThrownBy(() -> new AuthorizeTransactionCommand(
                CardId.of(UUID.randomUUID()),
                AccountId.of(UUID.randomUUID()),
                MerchantId.of("MERCHANT-001"),
                Money.of("100.00", "BRL"),
                MCC.of("5411"),
                Instant.now(),
                null
        )).isInstanceOf(NullPointerException.class);
    }
}
