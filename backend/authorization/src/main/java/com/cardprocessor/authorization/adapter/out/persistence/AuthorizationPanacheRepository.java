package com.cardprocessor.authorization.adapter.out.persistence;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;
import java.util.UUID;

/**
 * Panache repository for AuthorizationEntity.
 */
@ApplicationScoped
public class AuthorizationPanacheRepository implements PanacheRepositoryBase<AuthorizationEntity, UUID> {

    public Optional<AuthorizationEntity> findByIdempotencyKey(String idempotencyKey) {
        return find("idempotencyKey", idempotencyKey).firstResultOptional();
    }
}
