package com.cardprocessor.authorization.adapter.out.stub;

import com.cardprocessor.authorization.application.port.out.CreditLimitPort;
import com.cardprocessor.authorization.domain.model.AccountId;
import com.cardprocessor.shared.domain.Money;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

/**
 * Stub implementation of CreditLimitPort.
 * Always returns available limit and silently "reserves".
 * TODO: Replace with inter-module call to Credit-Limit bounded context.
 */
@ApplicationScoped
public class StubCreditLimitAdapter implements CreditLimitPort {

    private static final Logger LOG = Logger.getLogger(StubCreditLimitAdapter.class);

    @Override
    public boolean hasAvailableLimit(AccountId accountId, Money amount) {
        LOG.debugf("STUB: checking credit limit for account %s, amount %s — returning available", accountId, amount);
        return true;
    }

    @Override
    public void reserveLimit(AccountId accountId, Money amount) {
        LOG.debugf("STUB: reserving %s for account %s — no-op", amount, accountId);
    }
}
