package com.cardprocessor.authorization.domain.model;

import com.cardprocessor.authorization.domain.command.AuthorizeTransactionCommand;
import com.cardprocessor.authorization.domain.event.AuthorizationApproved;
import com.cardprocessor.authorization.domain.event.AuthorizationDeclined;
import com.cardprocessor.authorization.domain.event.AuthorizationRequested;
import com.cardprocessor.shared.domain.IdempotencyKey;
import com.cardprocessor.shared.domain.Money;
import com.cardprocessor.shared.event.BaseEvent;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Authorization Aggregate Root.
 * Protects domain invariants for credit card transaction authorization.
 * Emits domain events on state transitions.
 */
public class Authorization {

    private final AuthorizationId id;
    private final CardId cardId;
    private final AccountId accountId;
    private final MerchantId merchantId;
    private final Money amount;
    private final MCC mcc;
    private final Instant transactionDateTime;
    private final IdempotencyKey idempotencyKey;
    private final Instant createdAt;

    private AuthorizationStatus status;
    private DeclineReason declineReason;

    private final List<BaseEvent> domainEvents = new ArrayList<>();

    private Authorization(AuthorizationId id, CardId cardId, AccountId accountId,
                          MerchantId merchantId, Money amount, MCC mcc,
                          Instant transactionDateTime, IdempotencyKey idempotencyKey) {
        this.id = id;
        this.cardId = cardId;
        this.accountId = accountId;
        this.merchantId = merchantId;
        this.amount = amount;
        this.mcc = mcc;
        this.transactionDateTime = transactionDateTime;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = Instant.now();
        this.status = AuthorizationStatus.PENDING;
    }

    /**
     * Factory method: creates a new Authorization from a command.
     * Raises AuthorizationRequested event.
     */
    public static Authorization create(AuthorizeTransactionCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        var authorization = new Authorization(
                AuthorizationId.generate(),
                command.cardId(),
                command.accountId(),
                command.merchantId(),
                command.amount(),
                command.mcc(),
                command.transactionDateTime(),
                command.idempotencyKey()
        );

        authorization.raise(new AuthorizationRequested(
                authorization.id,
                authorization.cardId,
                authorization.accountId,
                authorization.merchantId,
                authorization.amount,
                authorization.mcc
        ));

        return authorization;
    }

    /**
     * Reconstitute an Authorization from persistence (no events raised).
     */
    public static Authorization reconstitute(AuthorizationId id, CardId cardId, AccountId accountId,
                                              MerchantId merchantId, Money amount, MCC mcc,
                                              Instant transactionDateTime, IdempotencyKey idempotencyKey,
                                              AuthorizationStatus status, DeclineReason declineReason) {
        var authorization = new Authorization(id, cardId, accountId, merchantId, amount, mcc,
                transactionDateTime, idempotencyKey);
        authorization.status = status;
        authorization.declineReason = declineReason;
        return authorization;
    }

    /**
     * Approve this authorization. Raises AuthorizationApproved event.
     * @throws IllegalStateException if not in PENDING status
     */
    public void approve() {
        assertPending();
        this.status = AuthorizationStatus.APPROVED;
        raise(new AuthorizationApproved(this.id, this.amount));
    }

    /**
     * Decline this authorization with a reason. Raises AuthorizationDeclined event.
     * @throws IllegalStateException if not in PENDING status
     */
    public void decline(DeclineReason reason) {
        Objects.requireNonNull(reason, "decline reason must not be null");
        assertPending();
        this.status = AuthorizationStatus.DECLINED;
        this.declineReason = reason;
        raise(new AuthorizationDeclined(this.id, reason));
    }

    /**
     * Reverse a previously approved authorization.
     * @throws IllegalStateException if not in APPROVED status
     */
    public void reverse() {
        if (this.status != AuthorizationStatus.APPROVED) {
            throw new IllegalStateException(
                    "Cannot reverse authorization in status: " + this.status);
        }
        this.status = AuthorizationStatus.REVERSED;
    }

    public boolean isApproved() {
        return this.status == AuthorizationStatus.APPROVED;
    }

    public boolean isDeclined() {
        return this.status == AuthorizationStatus.DECLINED;
    }

    public boolean isPending() {
        return this.status == AuthorizationStatus.PENDING;
    }

    /**
     * Returns and clears all pending domain events.
     */
    public List<BaseEvent> pullDomainEvents() {
        List<BaseEvent> events = Collections.unmodifiableList(new ArrayList<>(domainEvents));
        domainEvents.clear();
        return events;
    }

    private void raise(BaseEvent event) {
        domainEvents.add(event);
    }

    private void assertPending() {
        if (this.status != AuthorizationStatus.PENDING) {
            throw new IllegalStateException(
                    "Authorization is not pending, current status: " + this.status);
        }
    }

    // Getters — no setters, aggregate protects its invariants
    public AuthorizationId getId() { return id; }
    public CardId getCardId() { return cardId; }
    public AccountId getAccountId() { return accountId; }
    public MerchantId getMerchantId() { return merchantId; }
    public Money getAmount() { return amount; }
    public MCC getMcc() { return mcc; }
    public Instant getTransactionDateTime() { return transactionDateTime; }
    public IdempotencyKey getIdempotencyKey() { return idempotencyKey; }
    public Instant getCreatedAt() { return createdAt; }
    public AuthorizationStatus getStatus() { return status; }
    public DeclineReason getDeclineReason() { return declineReason; }
}
