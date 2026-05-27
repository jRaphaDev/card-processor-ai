package com.cardprocessor.authorization.adapter.out.persistence;

import com.cardprocessor.authorization.domain.model.AccountId;
import com.cardprocessor.authorization.domain.model.Authorization;
import com.cardprocessor.authorization.domain.model.AuthorizationId;
import com.cardprocessor.authorization.domain.model.AuthorizationStatus;
import com.cardprocessor.authorization.domain.model.CardId;
import com.cardprocessor.authorization.domain.model.DeclineReason;
import com.cardprocessor.authorization.domain.model.MCC;
import com.cardprocessor.authorization.domain.model.MerchantId;
import com.cardprocessor.shared.domain.IdempotencyKey;
import com.cardprocessor.shared.domain.Money;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;

/**
 * Maps between the Authorization domain aggregate and AuthorizationEntity.
 */
@ApplicationScoped
public class AuthorizationMapper {

    public AuthorizationEntity toEntity(Authorization domain) {
        AuthorizationEntity entity = new AuthorizationEntity();
        entity.setId(domain.getId().value());
        entity.setCardId(domain.getCardId().value());
        entity.setAccountId(domain.getAccountId().value());
        entity.setMerchantId(domain.getMerchantId().value());
        entity.setAmount(domain.getAmount().amount());
        entity.setCurrency(domain.getAmount().currency());
        entity.setMcc(domain.getMcc().value());
        entity.setTransactionDateTime(domain.getTransactionDateTime());
        entity.setIdempotencyKey(domain.getIdempotencyKey().value());
        entity.setStatus(domain.getStatus().name());
        entity.setDeclineReason(domain.getDeclineReason() != null ? domain.getDeclineReason().name() : null);
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(Instant.now());
        return entity;
    }

    public Authorization toDomain(AuthorizationEntity entity) {
        return Authorization.reconstitute(
                AuthorizationId.of(entity.getId()),
                CardId.of(entity.getCardId()),
                AccountId.of(entity.getAccountId()),
                MerchantId.of(entity.getMerchantId()),
                Money.of(entity.getAmount(), entity.getCurrency()),
                MCC.of(entity.getMcc()),
                entity.getTransactionDateTime(),
                IdempotencyKey.of(entity.getIdempotencyKey()),
                AuthorizationStatus.valueOf(entity.getStatus()),
                entity.getDeclineReason() != null ? DeclineReason.valueOf(entity.getDeclineReason()) : null
        );
    }
}
