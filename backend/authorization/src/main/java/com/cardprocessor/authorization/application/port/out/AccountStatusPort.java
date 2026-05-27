package com.cardprocessor.authorization.application.port.out;

import com.cardprocessor.authorization.domain.model.AccountId;

/**
 * Outbound port to check if a customer account is active.
 */
public interface AccountStatusPort {

    boolean isAccountActive(AccountId accountId);
}
