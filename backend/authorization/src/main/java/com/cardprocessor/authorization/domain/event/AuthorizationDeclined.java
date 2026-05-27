package com.cardprocessor.authorization.domain.event;

import com.cardprocessor.authorization.domain.model.AuthorizationId;
import com.cardprocessor.authorization.domain.model.DeclineReason;
import com.cardprocessor.shared.event.BaseEvent;

/**
 * Domain event raised when an authorization is declined.
 * Immutable.
 */
public final class AuthorizationDeclined extends BaseEvent {

    private final AuthorizationId authorizationId;
    private final DeclineReason reason;

    public AuthorizationDeclined(AuthorizationId authorizationId, DeclineReason reason) {
        super("AuthorizationDeclined", 1);
        this.authorizationId = authorizationId;
        this.reason = reason;
    }

    public AuthorizationId getAuthorizationId() {
        return authorizationId;
    }

    public DeclineReason getReason() {
        return reason;
    }
}
