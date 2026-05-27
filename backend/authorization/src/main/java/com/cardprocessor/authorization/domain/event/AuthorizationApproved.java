package com.cardprocessor.authorization.domain.event;

import com.cardprocessor.authorization.domain.model.AuthorizationId;
import com.cardprocessor.shared.domain.Money;
import com.cardprocessor.shared.event.BaseEvent;

/**
 * Domain event raised when an authorization is approved and limit is reserved.
 * Immutable.
 */
public final class AuthorizationApproved extends BaseEvent {

    private final AuthorizationId authorizationId;
    private final Money reservedAmount;

    public AuthorizationApproved(AuthorizationId authorizationId, Money reservedAmount) {
        super("AuthorizationApproved", 1);
        this.authorizationId = authorizationId;
        this.reservedAmount = reservedAmount;
    }

    public AuthorizationId getAuthorizationId() {
        return authorizationId;
    }

    public Money getReservedAmount() {
        return reservedAmount;
    }
}
