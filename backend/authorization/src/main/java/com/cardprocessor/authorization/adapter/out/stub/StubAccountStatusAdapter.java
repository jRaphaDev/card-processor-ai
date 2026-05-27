package com.cardprocessor.authorization.adapter.out.stub;

import com.cardprocessor.authorization.application.port.out.AccountStatusPort;
import com.cardprocessor.authorization.domain.model.AccountId;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

/**
 * Stub implementation of AccountStatusPort.
 * Always returns account as active until the Account bounded context is implemented.
 * TODO: Replace with inter-module call or REST client to Account context.
 */
@ApplicationScoped
public class StubAccountStatusAdapter implements AccountStatusPort {

    private static final Logger LOG = Logger.getLogger(StubAccountStatusAdapter.class);

    @Override
    public boolean isAccountActive(AccountId accountId) {
        LOG.debugf("STUB: checking account status for %s — returning active", accountId);
        return true;
    }
}
