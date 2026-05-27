package com.cardprocessor.authorization.application.port.in;

import com.cardprocessor.authorization.domain.model.AuthorizationId;
import com.cardprocessor.authorization.domain.model.AuthorizationStatus;
import com.cardprocessor.authorization.domain.model.DeclineReason;

import java.util.Objects;
import java.util.Optional;

/**
 * Result DTO returned by the authorization use case.
 * Decouples domain model from external consumers.
 */
public record AuthorizationResult(
        AuthorizationId authorizationId,
        AuthorizationStatus status,
        DeclineReason declineReason
) {

    public AuthorizationResult {
        Objects.requireNonNull(authorizationId, "authorizationId must not be null");
        Objects.requireNonNull(status, "status must not be null");
    }

    public static AuthorizationResult approved(AuthorizationId id) {
        return new AuthorizationResult(id, AuthorizationStatus.APPROVED, null);
    }

    public static AuthorizationResult declined(AuthorizationId id, DeclineReason reason) {
        return new AuthorizationResult(id, AuthorizationStatus.DECLINED, reason);
    }

    public boolean isApproved() {
        return status == AuthorizationStatus.APPROVED;
    }

    public Optional<DeclineReason> getDeclineReason() {
        return Optional.ofNullable(declineReason);
    }
}
