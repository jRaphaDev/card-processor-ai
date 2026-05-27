package com.cardprocessor.authorization.adapter.out.persistence;

import com.cardprocessor.authorization.domain.command.AuthorizeTransactionCommand;
import com.cardprocessor.authorization.domain.model.AccountId;
import com.cardprocessor.authorization.domain.model.Authorization;
import com.cardprocessor.authorization.domain.model.AuthorizationStatus;
import com.cardprocessor.authorization.domain.model.CardId;
import com.cardprocessor.authorization.domain.model.DeclineReason;
import com.cardprocessor.authorization.domain.model.MCC;
import com.cardprocessor.authorization.domain.model.MerchantId;
import com.cardprocessor.shared.domain.IdempotencyKey;
import com.cardprocessor.shared.domain.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AuthorizationMapperTest {

    private AuthorizationMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new AuthorizationMapper();
    }

    @Test
    void toEntity_shouldMapAllFieldsFromDomain() {
        Authorization domain = createApprovedAuthorization();

        AuthorizationEntity entity = mapper.toEntity(domain);

        assertThat(entity.getId()).isEqualTo(domain.getId().value());
        assertThat(entity.getCardId()).isEqualTo(domain.getCardId().value());
        assertThat(entity.getAccountId()).isEqualTo(domain.getAccountId().value());
        assertThat(entity.getMerchantId()).isEqualTo(domain.getMerchantId().value());
        assertThat(entity.getAmount()).isEqualByComparingTo(domain.getAmount().amount());
        assertThat(entity.getCurrency()).isEqualTo(domain.getAmount().currency());
        assertThat(entity.getMcc()).isEqualTo(domain.getMcc().value());
        assertThat(entity.getTransactionDateTime()).isEqualTo(domain.getTransactionDateTime());
        assertThat(entity.getIdempotencyKey()).isEqualTo(domain.getIdempotencyKey().value());
        assertThat(entity.getStatus()).isEqualTo("APPROVED");
        assertThat(entity.getDeclineReason()).isNull();
        assertThat(entity.getCreatedAt()).isEqualTo(domain.getCreatedAt());
        assertThat(entity.getUpdatedAt()).isNotNull();
    }

    @Test
    void toEntity_shouldMapDeclineReasonWhenPresent() {
        Authorization domain = createDeclinedAuthorization();

        AuthorizationEntity entity = mapper.toEntity(domain);

        assertThat(entity.getStatus()).isEqualTo("DECLINED");
        assertThat(entity.getDeclineReason()).isEqualTo("INSUFFICIENT_LIMIT");
    }

    @Test
    void toDomain_shouldReconstituteDomainFromEntity() {
        UUID id = UUID.randomUUID();
        UUID cardId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        Instant txTime = Instant.parse("2025-01-15T10:30:00Z");

        AuthorizationEntity entity = new AuthorizationEntity();
        entity.setId(id);
        entity.setCardId(cardId);
        entity.setAccountId(accountId);
        entity.setMerchantId("MERCHANT-001");
        entity.setAmount(new BigDecimal("100.50"));
        entity.setCurrency("BRL");
        entity.setMcc("5411");
        entity.setTransactionDateTime(txTime);
        entity.setIdempotencyKey("idem-key-123");
        entity.setStatus("APPROVED");
        entity.setDeclineReason(null);

        Authorization domain = mapper.toDomain(entity);

        assertThat(domain.getId().value()).isEqualTo(id);
        assertThat(domain.getCardId().value()).isEqualTo(cardId);
        assertThat(domain.getAccountId().value()).isEqualTo(accountId);
        assertThat(domain.getMerchantId().value()).isEqualTo("MERCHANT-001");
        assertThat(domain.getAmount().amount()).isEqualByComparingTo(new BigDecimal("100.50"));
        assertThat(domain.getAmount().currency()).isEqualTo("BRL");
        assertThat(domain.getMcc().value()).isEqualTo("5411");
        assertThat(domain.getTransactionDateTime()).isEqualTo(txTime);
        assertThat(domain.getIdempotencyKey().value()).isEqualTo("idem-key-123");
        assertThat(domain.getStatus()).isEqualTo(AuthorizationStatus.APPROVED);
        assertThat(domain.getDeclineReason()).isNull();
    }

    @Test
    void toDomain_shouldMapDeclineReason() {
        AuthorizationEntity entity = new AuthorizationEntity();
        entity.setId(UUID.randomUUID());
        entity.setCardId(UUID.randomUUID());
        entity.setAccountId(UUID.randomUUID());
        entity.setMerchantId("MERCHANT-001");
        entity.setAmount(new BigDecimal("50.00"));
        entity.setCurrency("BRL");
        entity.setMcc("5411");
        entity.setTransactionDateTime(Instant.now());
        entity.setIdempotencyKey("key-456");
        entity.setStatus("DECLINED");
        entity.setDeclineReason("CARD_INACTIVE");

        Authorization domain = mapper.toDomain(entity);

        assertThat(domain.getStatus()).isEqualTo(AuthorizationStatus.DECLINED);
        assertThat(domain.getDeclineReason()).isEqualTo(DeclineReason.CARD_INACTIVE);
    }

    @Test
    void roundTrip_shouldPreserveAllFields() {
        Authorization original = createApprovedAuthorization();

        AuthorizationEntity entity = mapper.toEntity(original);
        Authorization reconstructed = mapper.toDomain(entity);

        assertThat(reconstructed.getId()).isEqualTo(original.getId());
        assertThat(reconstructed.getCardId()).isEqualTo(original.getCardId());
        assertThat(reconstructed.getAccountId()).isEqualTo(original.getAccountId());
        assertThat(reconstructed.getMerchantId()).isEqualTo(original.getMerchantId());
        assertThat(reconstructed.getAmount()).isEqualTo(original.getAmount());
        assertThat(reconstructed.getMcc()).isEqualTo(original.getMcc());
        assertThat(reconstructed.getTransactionDateTime()).isEqualTo(original.getTransactionDateTime());
        assertThat(reconstructed.getIdempotencyKey()).isEqualTo(original.getIdempotencyKey());
        assertThat(reconstructed.getStatus()).isEqualTo(original.getStatus());
        assertThat(reconstructed.getDeclineReason()).isEqualTo(original.getDeclineReason());
    }

    private Authorization createApprovedAuthorization() {
        var command = new AuthorizeTransactionCommand(
                CardId.of(UUID.randomUUID()),
                AccountId.of(UUID.randomUUID()),
                MerchantId.of("MERCHANT-001"),
                Money.of("250.00", "BRL"),
                MCC.of("5411"),
                Instant.now(),
                IdempotencyKey.generate()
        );
        Authorization auth = Authorization.create(command);
        auth.approve();
        return auth;
    }

    private Authorization createDeclinedAuthorization() {
        var command = new AuthorizeTransactionCommand(
                CardId.of(UUID.randomUUID()),
                AccountId.of(UUID.randomUUID()),
                MerchantId.of("MERCHANT-002"),
                Money.of("500.00", "BRL"),
                MCC.of("5812"),
                Instant.now(),
                IdempotencyKey.generate()
        );
        Authorization auth = Authorization.create(command);
        auth.decline(DeclineReason.INSUFFICIENT_LIMIT);
        return auth;
    }
}
