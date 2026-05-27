package com.cardprocessor.authorization.adapter.out.stub;

import com.cardprocessor.authorization.application.port.out.CardStatusPort;
import com.cardprocessor.authorization.domain.model.CardId;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

/**
 * Stub implementation of CardStatusPort.
 * Always returns card as active until the Card bounded context is implemented.
 * TODO: Replace with inter-module call or REST client to Card context.
 */
@ApplicationScoped
public class StubCardStatusAdapter implements CardStatusPort {

    private static final Logger LOG = Logger.getLogger(StubCardStatusAdapter.class);

    @Override
    public boolean isCardActive(CardId cardId) {
        LOG.debugf("STUB: checking card status for %s — returning active", cardId);
        return true;
    }
}
