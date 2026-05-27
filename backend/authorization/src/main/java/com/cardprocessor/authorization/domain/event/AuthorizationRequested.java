package com.cardprocessor.authorization.domain.event;

import com.cardprocessor.authorization.domain.model.AccountId;
import com.cardprocessor.authorization.domain.model.AuthorizationId;
import com.cardprocessor.authorization.domain.model.CardId;
import com.cardprocessor.authorization.domain.model.MCC;
import com.cardprocessor.authorization.domain.model.MerchantId;
import com.cardprocessor.shared.domain.Money;
import com.cardprocessor.shared.event.BaseEvent;

/**
 * Domain event raised when a new authorization is requested.
 * Immutable.
 */
public final class AuthorizationRequested extends BaseEvent {

    private final AuthorizationId authorizationId;
    private final CardId cardId;
    private final AccountId accountId;
    private final MerchantId merchantId;
    private final Money amount;
    private final MCC mcc;

    public AuthorizationRequested(AuthorizationId authorizationId, CardId cardId,
                                   AccountId accountId, MerchantId merchantId,
                                   Money amount, MCC mcc) {
        super("AuthorizationRequested", 1);
        this.authorizationId = authorizationId;
        this.cardId = cardId;
        this.accountId = accountId;
        this.merchantId = merchantId;
        this.amount = amount;
        this.mcc = mcc;
    }

    public AuthorizationId getAuthorizationId() {
        return authorizationId;
    }

    public CardId getCardId() {
        return cardId;
    }

    public AccountId getAccountId() {
        return accountId;
    }

    public MerchantId getMerchantId() {
        return merchantId;
    }

    public Money getAmount() {
        return amount;
    }

    public MCC getMcc() {
        return mcc;
    }
}
