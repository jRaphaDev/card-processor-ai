package com.cardprocessor.authorization.adapter.out.messaging;

import com.cardprocessor.authorization.adapter.out.persistence.OutboxEventEntity;
import com.cardprocessor.authorization.adapter.out.persistence.OutboxPanacheRepository;
import com.cardprocessor.authorization.domain.event.AuthorizationApproved;
import com.cardprocessor.authorization.domain.event.AuthorizationDeclined;
import com.cardprocessor.authorization.domain.event.AuthorizationRequested;
import com.cardprocessor.authorization.domain.model.AccountId;
import com.cardprocessor.authorization.domain.model.AuthorizationId;
import com.cardprocessor.authorization.domain.model.CardId;
import com.cardprocessor.authorization.domain.model.DeclineReason;
import com.cardprocessor.authorization.domain.model.MCC;
import com.cardprocessor.authorization.domain.model.MerchantId;
import com.cardprocessor.shared.domain.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class OutboxEventPublisherTest {

    private OutboxPanacheRepository outboxRepository;
    private OutboxEventPublisher publisher;

    @BeforeEach
    void setUp() {
        outboxRepository = mock(OutboxPanacheRepository.class);
        publisher = new OutboxEventPublisher(outboxRepository);
    }

    @Test
    void publishAll_shouldPersistAuthorizationRequestedEvent() {
        AuthorizationId authId = AuthorizationId.generate();
        AuthorizationRequested event = new AuthorizationRequested(
                authId, CardId.of(UUID.randomUUID()), AccountId.of(UUID.randomUUID()),
                MerchantId.of("MERCHANT-001"), Money.of("100.00", "BRL"), MCC.of("5411")
        );

        publisher.publishAll(List.of(event));

        ArgumentCaptor<OutboxEventEntity> captor = ArgumentCaptor.forClass(OutboxEventEntity.class);
        verify(outboxRepository).persist(captor.capture());

        OutboxEventEntity saved = captor.getValue();
        assertThat(saved.getId()).isEqualTo(event.getEventId());
        assertThat(saved.getAggregateType()).isEqualTo("Authorization");
        assertThat(saved.getAggregateId()).isEqualTo(authId.value());
        assertThat(saved.getEventType()).isEqualTo("AuthorizationRequested");
        assertThat(saved.getPayload()).contains("authorizationId");
        assertThat(saved.getPayload()).contains("MERCHANT-001");
        assertThat(saved.isPublished()).isFalse();
    }

    @Test
    void publishAll_shouldPersistAuthorizationApprovedEvent() {
        AuthorizationId authId = AuthorizationId.generate();
        AuthorizationApproved event = new AuthorizationApproved(authId, Money.of("200.00", "BRL"));

        publisher.publishAll(List.of(event));

        ArgumentCaptor<OutboxEventEntity> captor = ArgumentCaptor.forClass(OutboxEventEntity.class);
        verify(outboxRepository).persist(captor.capture());

        OutboxEventEntity saved = captor.getValue();
        assertThat(saved.getEventType()).isEqualTo("AuthorizationApproved");
        assertThat(saved.getPayload()).contains("200.00");
        assertThat(saved.getPayload()).contains("BRL");
    }

    @Test
    void publishAll_shouldPersistAuthorizationDeclinedEvent() {
        AuthorizationId authId = AuthorizationId.generate();
        AuthorizationDeclined event = new AuthorizationDeclined(authId, DeclineReason.CARD_INACTIVE);

        publisher.publishAll(List.of(event));

        ArgumentCaptor<OutboxEventEntity> captor = ArgumentCaptor.forClass(OutboxEventEntity.class);
        verify(outboxRepository).persist(captor.capture());

        OutboxEventEntity saved = captor.getValue();
        assertThat(saved.getEventType()).isEqualTo("AuthorizationDeclined");
        assertThat(saved.getPayload()).contains("CARD_INACTIVE");
    }

    @Test
    void publishAll_shouldPersistMultipleEvents() {
        AuthorizationId authId = AuthorizationId.generate();
        AuthorizationRequested requested = new AuthorizationRequested(
                authId, CardId.of(UUID.randomUUID()), AccountId.of(UUID.randomUUID()),
                MerchantId.of("MERCHANT-001"), Money.of("100.00", "BRL"), MCC.of("5411")
        );
        AuthorizationApproved approved = new AuthorizationApproved(authId, Money.of("100.00", "BRL"));

        publisher.publishAll(List.of(requested, approved));

        verify(outboxRepository, times(2)).persist(org.mockito.ArgumentMatchers.any(OutboxEventEntity.class));
    }

    @Test
    void publishAll_shouldHandleEmptyList() {
        publisher.publishAll(List.of());

        verify(outboxRepository, times(0)).persist(org.mockito.ArgumentMatchers.any(OutboxEventEntity.class));
    }
}
