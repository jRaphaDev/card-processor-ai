package com.cardprocessor.authorization.adapter.out.persistence;

import com.cardprocessor.authorization.domain.command.AuthorizeTransactionCommand;
import com.cardprocessor.authorization.domain.model.AccountId;
import com.cardprocessor.authorization.domain.model.Authorization;
import com.cardprocessor.authorization.domain.model.CardId;
import com.cardprocessor.authorization.domain.model.MCC;
import com.cardprocessor.authorization.domain.model.MerchantId;
import com.cardprocessor.shared.domain.IdempotencyKey;
import com.cardprocessor.shared.domain.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthorizationPersistenceAdapterTest {

    private AuthorizationPanacheRepository repository;
    private AuthorizationMapper mapper;
    private AuthorizationPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        repository = mock(AuthorizationPanacheRepository.class);
        mapper = new AuthorizationMapper();
        adapter = new AuthorizationPersistenceAdapter(repository, mapper);
    }

    @Test
    void save_shouldMapAndPersistEntity() {
        Authorization authorization = createAuthorization();

        adapter.save(authorization);

        ArgumentCaptor<AuthorizationEntity> captor = ArgumentCaptor.forClass(AuthorizationEntity.class);
        verify(repository).persist(captor.capture());

        AuthorizationEntity persisted = captor.getValue();
        assertThat(persisted.getId()).isEqualTo(authorization.getId().value());
        assertThat(persisted.getStatus()).isEqualTo("APPROVED");
    }

    @Test
    void findByIdempotencyKey_shouldReturnEmpty_whenNotFound() {
        IdempotencyKey key = IdempotencyKey.of("non-existent");
        when(repository.findByIdempotencyKey("non-existent")).thenReturn(Optional.empty());

        Optional<Authorization> result = adapter.findByIdempotencyKey(key);

        assertThat(result).isEmpty();
    }

    @Test
    void findByIdempotencyKey_shouldReturnDomain_whenFound() {
        String keyValue = "existing-key";
        AuthorizationEntity entity = createEntity(keyValue);
        when(repository.findByIdempotencyKey(keyValue)).thenReturn(Optional.of(entity));

        Optional<Authorization> result = adapter.findByIdempotencyKey(IdempotencyKey.of(keyValue));

        assertThat(result).isPresent();
        assertThat(result.get().getIdempotencyKey().value()).isEqualTo(keyValue);
    }

    @Test
    void findByIdempotencyKey_shouldDelegateToRepository() {
        IdempotencyKey key = IdempotencyKey.of("test-key");
        when(repository.findByIdempotencyKey("test-key")).thenReturn(Optional.empty());

        adapter.findByIdempotencyKey(key);

        verify(repository).findByIdempotencyKey("test-key");
    }

    private Authorization createAuthorization() {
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

    private AuthorizationEntity createEntity(String idempotencyKey) {
        AuthorizationEntity entity = new AuthorizationEntity();
        entity.setId(UUID.randomUUID());
        entity.setCardId(UUID.randomUUID());
        entity.setAccountId(UUID.randomUUID());
        entity.setMerchantId("MERCHANT-001");
        entity.setAmount(new java.math.BigDecimal("100.00"));
        entity.setCurrency("BRL");
        entity.setMcc("5411");
        entity.setTransactionDateTime(Instant.now());
        entity.setIdempotencyKey(idempotencyKey);
        entity.setStatus("APPROVED");
        entity.setDeclineReason(null);
        return entity;
    }
}
