package com.cardprocessor.authorization.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MerchantIdTest {

    @Test
    void shouldCreateValidMerchantId() {
        MerchantId id = MerchantId.of("MERCHANT-001");
        assertThat(id.value()).isEqualTo("MERCHANT-001");
    }

    @Test
    void shouldRejectNull() {
        assertThatThrownBy(() -> MerchantId.of(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectBlank() {
        assertThatThrownBy(() -> MerchantId.of("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("blank");
    }

    @Test
    void shouldBeEqualForSameValue() {
        assertThat(MerchantId.of("M1")).isEqualTo(MerchantId.of("M1"));
    }
}
