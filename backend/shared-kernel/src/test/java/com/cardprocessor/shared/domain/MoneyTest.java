package com.cardprocessor.shared.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void shouldCreateMoneyWithValidValues() {
        Money money = Money.of(new BigDecimal("100.50"), "BRL");
        assertThat(money.amount()).isEqualByComparingTo("100.50");
        assertThat(money.currency()).isEqualTo("BRL");
    }

    @Test
    void shouldScaleToTwoDecimalPlaces() {
        Money money = Money.of(new BigDecimal("100.999"), "BRL");
        assertThat(money.amount()).isEqualByComparingTo("101.00");
    }

    @Test
    void shouldCreateFromString() {
        Money money = Money.of("50.25", "USD");
        assertThat(money.amount()).isEqualByComparingTo("50.25");
    }

    @Test
    void shouldCreateZero() {
        Money zero = Money.zero("BRL");
        assertThat(zero.isZero()).isTrue();
        assertThat(zero.currency()).isEqualTo("BRL");
    }

    @Test
    void shouldAddSameCurrency() {
        Money a = Money.of("100.00", "BRL");
        Money b = Money.of("50.00", "BRL");
        Money result = a.add(b);
        assertThat(result.amount()).isEqualByComparingTo("150.00");
    }

    @Test
    void shouldSubtractSameCurrency() {
        Money a = Money.of("100.00", "BRL");
        Money b = Money.of("30.00", "BRL");
        Money result = a.subtract(b);
        assertThat(result.amount()).isEqualByComparingTo("70.00");
    }

    @Test
    void shouldRejectDifferentCurrencyAdd() {
        Money brl = Money.of("100.00", "BRL");
        Money usd = Money.of("50.00", "USD");
        assertThatThrownBy(() -> brl.add(usd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("different currencies");
    }

    @Test
    void shouldRejectDifferentCurrencySubtract() {
        Money brl = Money.of("100.00", "BRL");
        Money usd = Money.of("50.00", "USD");
        assertThatThrownBy(() -> brl.subtract(usd))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldCompareGreaterThan() {
        Money a = Money.of("100.00", "BRL");
        Money b = Money.of("50.00", "BRL");
        assertThat(a.isGreaterThan(b)).isTrue();
        assertThat(b.isGreaterThan(a)).isFalse();
    }

    @Test
    void shouldCompareGreaterThanOrEqual() {
        Money a = Money.of("100.00", "BRL");
        Money b = Money.of("100.00", "BRL");
        assertThat(a.isGreaterThanOrEqual(b)).isTrue();
    }

    @Test
    void shouldDetectNegative() {
        Money negative = Money.of("-10.00", "BRL");
        assertThat(negative.isNegative()).isTrue();
        assertThat(negative.isPositive()).isFalse();
    }

    @Test
    void shouldDetectPositive() {
        Money positive = Money.of("10.00", "BRL");
        assertThat(positive.isPositive()).isTrue();
        assertThat(positive.isNegative()).isFalse();
    }

    @Test
    void shouldRejectNullAmount() {
        assertThatThrownBy(() -> Money.of((BigDecimal) null, "BRL"))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullCurrency() {
        assertThatThrownBy(() -> Money.of("100.00", null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectInvalidCurrencyLength() {
        assertThatThrownBy(() -> Money.of("100.00", "BR"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("3-letter ISO code");
    }

    @Test
    void shouldBeEqualForSameValues() {
        Money a = Money.of("100.00", "BRL");
        Money b = Money.of("100.00", "BRL");
        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }
}
