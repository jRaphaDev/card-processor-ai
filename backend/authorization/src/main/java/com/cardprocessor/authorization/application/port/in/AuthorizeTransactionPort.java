package com.cardprocessor.authorization.application.port.in;

import com.cardprocessor.authorization.domain.command.AuthorizeTransactionCommand;

/**
 * Inbound port — use case interface for authorizing a transaction.
 */
public interface AuthorizeTransactionPort {

    AuthorizationResult execute(AuthorizeTransactionCommand command);
}
