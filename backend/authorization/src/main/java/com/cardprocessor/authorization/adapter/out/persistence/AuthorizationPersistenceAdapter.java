package com.cardprocessor.authorization.adapter.out.persistence;

import com.cardprocessor.authorization.application.port.out.FindAuthorizationByIdempotencyKeyPort;
import com.cardprocessor.authorization.application.port.out.SaveAuthorizationPort;
import com.cardprocessor.authorization.domain.model.Authorization;
import com.cardprocessor.shared.domain.IdempotencyKey;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.Optional;

/**
 * Persistence adapter implementing outbound ports for authorization storage.
 * Uses Panache/JPA with optimistic locking (@Version).
 */
@ApplicationScoped
public class AuthorizationPersistenceAdapter implements SaveAuthorizationPort, FindAuthorizationByIdempotencyKeyPort {

    private final AuthorizationPanacheRepository repository;
    private final AuthorizationMapper mapper;

    @Inject
    public AuthorizationPersistenceAdapter(AuthorizationPanacheRepository repository,
                                           AuthorizationMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public void save(Authorization authorization) {
        AuthorizationEntity entity = mapper.toEntity(authorization);
        repository.persist(entity);
    }

    @Override
    public Optional<Authorization> findByIdempotencyKey(IdempotencyKey key) {
        return repository.findByIdempotencyKey(key.value())
                .map(mapper::toDomain);
    }
}
