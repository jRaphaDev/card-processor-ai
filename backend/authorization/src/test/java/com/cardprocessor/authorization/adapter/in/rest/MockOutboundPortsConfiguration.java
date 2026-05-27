package com.cardprocessor.authorization.adapter.in.rest;

import com.cardprocessor.authorization.application.port.out.AccountStatusPort;
import com.cardprocessor.authorization.application.port.out.CardStatusPort;
import com.cardprocessor.authorization.application.port.out.CreditLimitPort;
import com.cardprocessor.authorization.application.port.out.FindAuthorizationByIdempotencyKeyPort;
import com.cardprocessor.authorization.application.port.out.PublishAuthorizationEventPort;
import com.cardprocessor.authorization.application.port.out.SaveAuthorizationPort;
import io.quarkus.test.Mock;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

/**
 * Provides stub CDI beans for outbound ports so that Quarkus can boot
 * during integration tests. The actual AuthorizeTransactionPort is mocked
 * via @InjectMock in the test class.
 */
public class MockOutboundPortsConfiguration {

    @Mock
    @ApplicationScoped
    public static class MockFindAuthorizationByIdempotencyKeyPort implements FindAuthorizationByIdempotencyKeyPort {
        @Override
        public Optional<com.cardprocessor.authorization.domain.model.Authorization> findByIdempotencyKey(
                com.cardprocessor.shared.domain.IdempotencyKey key) {
            return Optional.empty();
        }
    }

    @Mock
    @ApplicationScoped
    public static class MockCardStatusPort implements CardStatusPort {
        @Override
        public boolean isCardActive(com.cardprocessor.authorization.domain.model.CardId cardId) {
            return true;
        }
    }

    @Mock
    @ApplicationScoped
    public static class MockAccountStatusPort implements AccountStatusPort {
        @Override
        public boolean isAccountActive(com.cardprocessor.authorization.domain.model.AccountId accountId) {
            return true;
        }
    }

    @Mock
    @ApplicationScoped
    public static class MockCreditLimitPort implements CreditLimitPort {
        @Override
        public boolean hasAvailableLimit(com.cardprocessor.authorization.domain.model.AccountId accountId,
                                         com.cardprocessor.shared.domain.Money amount) {
            return true;
        }

        @Override
        public void reserveLimit(com.cardprocessor.authorization.domain.model.AccountId accountId,
                                 com.cardprocessor.shared.domain.Money amount) {
        }
    }

    @Mock
    @ApplicationScoped
    public static class MockSaveAuthorizationPort implements SaveAuthorizationPort {
        @Override
        public void save(com.cardprocessor.authorization.domain.model.Authorization authorization) {
        }
    }

    @Mock
    @ApplicationScoped
    public static class MockPublishAuthorizationEventPort implements PublishAuthorizationEventPort {
        @Override
        public void publishAll(java.util.List<com.cardprocessor.shared.event.BaseEvent> events) {
        }
    }
}
