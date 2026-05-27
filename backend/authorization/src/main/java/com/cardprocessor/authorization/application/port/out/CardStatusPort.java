package com.cardprocessor.authorization.application.port.out;

import com.cardprocessor.authorization.domain.model.CardId;

/**
 * Outbound port to check if a card is active and eligible for transactions.
 */
public interface CardStatusPort {

    boolean isCardActive(CardId cardId);
}
