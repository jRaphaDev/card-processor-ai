package com.cardprocessor.authorization.adapter.out.messaging;

import com.cardprocessor.authorization.adapter.out.persistence.OutboxEventEntity;
import com.cardprocessor.authorization.adapter.out.persistence.OutboxPanacheRepository;
import com.cardprocessor.authorization.application.port.out.PublishAuthorizationEventPort;
import com.cardprocessor.authorization.domain.event.AuthorizationApproved;
import com.cardprocessor.authorization.domain.event.AuthorizationDeclined;
import com.cardprocessor.authorization.domain.event.AuthorizationRequested;
import com.cardprocessor.shared.event.BaseEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implements the PublishAuthorizationEventPort using the Transactional Outbox pattern.
 * Events are persisted to the outbox_events table within the same transaction as the
 * aggregate mutation. A separate relay process publishes them to Kafka.
 */
@ApplicationScoped
public class OutboxEventPublisher implements PublishAuthorizationEventPort {

    private static final String AGGREGATE_TYPE = "Authorization";

    private final OutboxPanacheRepository outboxRepository;

    @Inject
    public OutboxEventPublisher(OutboxPanacheRepository outboxRepository) {
        this.outboxRepository = outboxRepository;
    }

    @Override
    @Transactional
    public void publishAll(List<BaseEvent> events) {
        for (BaseEvent event : events) {
            OutboxEventEntity outboxEntry = new OutboxEventEntity(
                    event.getEventId(),
                    AGGREGATE_TYPE,
                    extractAggregateId(event),
                    event.getEventType(),
                    serializePayload(event),
                    event.getOccurredAt()
            );
            outboxRepository.persist(outboxEntry);
        }
    }

    private UUID extractAggregateId(BaseEvent event) {
        if (event instanceof AuthorizationRequested e) {
            return e.getAuthorizationId().value();
        } else if (event instanceof AuthorizationApproved e) {
            return e.getAuthorizationId().value();
        } else if (event instanceof AuthorizationDeclined e) {
            return e.getAuthorizationId().value();
        }
        throw new IllegalArgumentException("Unknown event type: " + event.getEventType());
    }

    private String serializePayload(BaseEvent event) {
        // Simple JSON serialization — can be replaced with Jackson ObjectMapper if needed
        if (event instanceof AuthorizationRequested e) {
            return String.format(
                    "{\"authorizationId\":\"%s\",\"cardId\":\"%s\",\"accountId\":\"%s\","
                            + "\"merchantId\":\"%s\",\"amount\":\"%s\",\"currency\":\"%s\",\"mcc\":\"%s\"}",
                    e.getAuthorizationId(), e.getCardId(), e.getAccountId(),
                    e.getMerchantId(), e.getAmount().amount(), e.getAmount().currency(), e.getMcc()
            );
        } else if (event instanceof AuthorizationApproved e) {
            return String.format(
                    "{\"authorizationId\":\"%s\",\"amount\":\"%s\",\"currency\":\"%s\"}",
                    e.getAuthorizationId(), e.getReservedAmount().amount(), e.getReservedAmount().currency()
            );
        } else if (event instanceof AuthorizationDeclined e) {
            return String.format(
                    "{\"authorizationId\":\"%s\",\"reason\":\"%s\"}",
                    e.getAuthorizationId(), e.getReason()
            );
        }
        throw new IllegalArgumentException("Cannot serialize unknown event: " + event.getEventType());
    }
}
