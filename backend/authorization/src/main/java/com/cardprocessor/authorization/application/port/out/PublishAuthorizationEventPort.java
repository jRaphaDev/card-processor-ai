package com.cardprocessor.authorization.application.port.out;

import com.cardprocessor.shared.event.BaseEvent;

import java.util.List;

/**
 * Outbound port for publishing domain events after an authorization decision.
 */
public interface PublishAuthorizationEventPort {

    void publishAll(List<BaseEvent> events);
}
