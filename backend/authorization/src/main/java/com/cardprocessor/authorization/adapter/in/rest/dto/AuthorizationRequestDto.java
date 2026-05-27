package com.cardprocessor.authorization.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * REST request DTO for the authorization endpoint.
 * Maps to the OpenAPI AuthorizationRequest schema.
 */
public record AuthorizationRequestDto(
        @NotNull(message = "cardId is required")
        String cardId,

        @NotNull(message = "accountId is required")
        String accountId,

        @NotBlank(message = "merchantId is required")
        String merchantId,

        @NotNull(message = "amount is required")
        @Positive(message = "amount must be positive")
        BigDecimal amount,

        @NotBlank(message = "currency is required")
        @Pattern(regexp = "[A-Z]{3}", message = "currency must be a 3-letter ISO code")
        String currency,

        @NotBlank(message = "mcc is required")
        @Pattern(regexp = "\\d{4}", message = "mcc must be a 4-digit code")
        String mcc
) {
}
