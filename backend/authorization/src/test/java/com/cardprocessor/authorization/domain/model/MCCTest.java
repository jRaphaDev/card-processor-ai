package com.cardprocessor.authorization.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MCCTest {

    @Test
    void shouldCreateValidMCC() {
        MCC mcc = MCC.of("5411");
        assertThat(mcc.value()).isEqualTo("5411");
    }

    @Test
    void shouldRejectNull() {
        assertThatThrownBy(() -> MCC.of(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectLessThan4Digits() {
        assertThatThrownBy(() -> MCC.of("541"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("4-digit");
    }

    @Test
    void shouldRejectMoreThan4Digits() {
        assertThatThrownBy(() -> MCC.of("54111"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNonDigits() {
        assertThatThrownBy(() -> MCC.of("54AB"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldBeEqualForSameValue() {
        assertThat(MCC.of("5411")).isEqualTo(MCC.of("5411"));
    }
}
