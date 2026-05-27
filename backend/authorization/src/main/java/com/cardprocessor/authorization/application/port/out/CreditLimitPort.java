package com.cardprocessor.authorization.application.port.out;

import com.cardprocessor.authorization.domain.model.AccountId;
import com.cardprocessor.shared.domain.Money;

/**
 * Outbound port for credit limit operations.
 * Checks available limit and reserves funds for an authorization.
 */
public interface CreditLimitPort {

    /**
     * Check if the account has sufficient available limit for the given amount.
     */
    boolean hasAvailableLimit(AccountId accountId, Money amount);

    /**
     * Reserve (block) the given amount from the account's available limit.
     * Must be called only after authorization is approved.
     */
    void reserveLimit(AccountId accountId, Money amount);
}
