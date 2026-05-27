package com.cardprocessor.authorization.application.usecase;

import com.cardprocessor.authorization.application.port.in.AuthorizationResult;
import com.cardprocessor.authorization.application.port.in.AuthorizeTransactionPort;
import com.cardprocessor.authorization.application.port.out.AccountStatusPort;
import com.cardprocessor.authorization.application.port.out.CardStatusPort;
import com.cardprocessor.authorization.application.port.out.CreditLimitPort;
import com.cardprocessor.authorization.application.port.out.FindAuthorizationByIdempotencyKeyPort;
import com.cardprocessor.authorization.application.port.out.PublishAuthorizationEventPort;
import com.cardprocessor.authorization.application.port.out.SaveAuthorizationPort;
import com.cardprocessor.authorization.domain.command.AuthorizeTransactionCommand;
import com.cardprocessor.authorization.domain.model.Authorization;
import com.cardprocessor.authorization.domain.model.DeclineReason;
import com.cardprocessor.shared.event.BaseEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Objects;

/**
 * Use case implementation for authorizing a credit card transaction.
 *
 * Rules enforced:
 * 1. Idempotency — duplicate key returns same result
 * 2. Card must be active
 * 3. Account must be active
 * 4. Available credit limit must be sufficient
 * 5. On approval, reserve the limit
 * 6. Persist authorization
 * 7. Publish domain events
 */
@ApplicationScoped
public class AuthorizeTransactionUseCase implements AuthorizeTransactionPort {

    private final FindAuthorizationByIdempotencyKeyPort findByIdempotencyKey;
    private final CardStatusPort cardStatus;
    private final AccountStatusPort accountStatus;
    private final CreditLimitPort creditLimit;
    private final SaveAuthorizationPort saveAuthorization;
    private final PublishAuthorizationEventPort publishEvents;

    @Inject
    public AuthorizeTransactionUseCase(
            FindAuthorizationByIdempotencyKeyPort findByIdempotencyKey,
            CardStatusPort cardStatus,
            AccountStatusPort accountStatus,
            CreditLimitPort creditLimit,
            SaveAuthorizationPort saveAuthorization,
            PublishAuthorizationEventPort publishEvents) {
        this.findByIdempotencyKey = Objects.requireNonNull(findByIdempotencyKey);
        this.cardStatus = Objects.requireNonNull(cardStatus);
        this.accountStatus = Objects.requireNonNull(accountStatus);
        this.creditLimit = Objects.requireNonNull(creditLimit);
        this.saveAuthorization = Objects.requireNonNull(saveAuthorization);
        this.publishEvents = Objects.requireNonNull(publishEvents);
    }

    @Override
    public AuthorizationResult execute(AuthorizeTransactionCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        // 1. Idempotency check
        var existing = findByIdempotencyKey.findByIdempotencyKey(command.idempotencyKey());
        if (existing.isPresent()) {
            return toResult(existing.get());
        }

        // 2. Create the authorization aggregate (raises AuthorizationRequested)
        Authorization authorization = Authorization.create(command);

        // 3. Check card status
        if (!cardStatus.isCardActive(command.cardId())) {
            authorization.decline(DeclineReason.CARD_INACTIVE);
            return persist(authorization);
        }

        // 4. Check account status
        if (!accountStatus.isAccountActive(command.accountId())) {
            authorization.decline(DeclineReason.ACCOUNT_INACTIVE);
            return persist(authorization);
        }

        // 5. Check credit limit
        if (!creditLimit.hasAvailableLimit(command.accountId(), command.amount())) {
            authorization.decline(DeclineReason.INSUFFICIENT_LIMIT);
            return persist(authorization);
        }

        // 6. Approve and reserve limit
        authorization.approve();
        creditLimit.reserveLimit(command.accountId(), command.amount());

        return persist(authorization);
    }

    private AuthorizationResult persist(Authorization authorization) {
        saveAuthorization.save(authorization);

        List<BaseEvent> events = authorization.pullDomainEvents();
        publishEvents.publishAll(events);

        return toResult(authorization);
    }

    private AuthorizationResult toResult(Authorization authorization) {
        if (authorization.isApproved()) {
            return AuthorizationResult.approved(authorization.getId());
        }
        return AuthorizationResult.declined(authorization.getId(), authorization.getDeclineReason());
    }
}
