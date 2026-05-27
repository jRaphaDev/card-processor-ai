package com.cardprocessor.authorization.application.port.out;

import com.cardprocessor.authorization.domain.model.Authorization;
import com.cardprocessor.shared.domain.IdempotencyKey;

import java.util.Optional;

/**
 * Outbound port for finding an existing authorization by its idempotency key.
 * Enables duplicate request detection.
 */
public interface FindAuthorizationByIdempotencyKeyPort {

    Optional<Authorization> findByIdempotencyKey(IdempotencyKey key);
}
