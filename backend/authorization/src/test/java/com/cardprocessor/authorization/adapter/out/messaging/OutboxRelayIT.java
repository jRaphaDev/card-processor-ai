package com.cardprocessor.authorization.adapter.out.messaging;

import com.cardprocessor.authorization.adapter.out.persistence.OutboxEventEntity;
import com.cardprocessor.authorization.adapter.out.persistence.OutboxPanacheRepository;
import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.reactive.messaging.kafka.Record;
import io.smallrye.reactive.messaging.memory.InMemoryConnector;
import io.smallrye.reactive.messaging.memory.InMemorySink;
import jakarta.enterprise.inject.Any;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.reactive.messaging.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test — verifies the outbox relay end-to-end:
 * outbox_events table → OutboxRelayScheduler → Kafka channel (in-memory).
 */
@QuarkusTest
class OutboxRelayIT {

    @Inject
    OutboxPanacheRepository outboxRepository;

    @Inject
    OutboxRelayScheduler relayScheduler;

    @Inject
    @Any
    InMemoryConnector connector;

    private InMemorySink<Record<String, String>> sink;

    @BeforeEach
    void setUp() {
        sink = connector.sink("authorization-events-out");
        sink.clear();
    }

    @Test
    @Transactional
    void shouldRelayOutboxEventToKafkaChannel() {
        UUID eventId = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        Instant occurredAt = Instant.parse("2025-06-01T12:00:00Z");

        OutboxEventEntity outboxEvent = new OutboxEventEntity(
                eventId, "Authorization", aggregateId,
                "AuthorizationApproved",
                "{\"authorizationId\":\"" + aggregateId + "\",\"amount\":\"250.00\",\"currency\":\"BRL\"}",
                occurredAt
        );
        outboxRepository.persist(outboxEvent);

        relayScheduler.relay();

        assertThat(sink.received()).hasSize(1);

        Message<Record<String, String>> message = sink.received().get(0);
        Record<String, String> record = message.getPayload();

        assertThat(record.key()).isEqualTo(aggregateId.toString());
        assertThat(record.value()).contains("\"eventId\":\"" + eventId + "\"");
        assertThat(record.value()).contains("\"eventType\":\"AuthorizationApproved\"");
        assertThat(record.value()).contains("\"aggregateId\":\"" + aggregateId + "\"");
        assertThat(record.value()).contains("\"payload\":{");
        assertThat(record.value()).contains("250.00");
    }

    @Test
    @Transactional
    void shouldMarkEventAsPublishedAfterRelay() {
        UUID eventId = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();

        OutboxEventEntity outboxEvent = new OutboxEventEntity(
                eventId, "Authorization", aggregateId,
                "AuthorizationRequested",
                "{\"authorizationId\":\"" + aggregateId + "\"}",
                Instant.now()
        );
        outboxRepository.persist(outboxEvent);

        relayScheduler.relay();

        OutboxEventEntity updated = outboxRepository.findById(eventId);
        assertThat(updated.isPublished()).isTrue();
        assertThat(updated.getPublishedAt()).isNotNull();
    }

    @Test
    void shouldNotRelayAlreadyPublishedEvents() {
        // No unpublished events in DB
        relayScheduler.relay();
        assertThat(sink.received()).isEmpty();
    }

    @Test
    @Transactional
    void shouldRelayMultipleEventsPreservingOrder() {
        UUID aggId1 = UUID.randomUUID();
        UUID aggId2 = UUID.randomUUID();

        OutboxEventEntity event1 = new OutboxEventEntity(
                UUID.randomUUID(), "Authorization", aggId1,
                "AuthorizationRequested",
                "{\"authorizationId\":\"" + aggId1 + "\"}",
                Instant.now().minusSeconds(2)
        );
        OutboxEventEntity event2 = new OutboxEventEntity(
                UUID.randomUUID(), "Authorization", aggId2,
                "AuthorizationDeclined",
                "{\"authorizationId\":\"" + aggId2 + "\",\"reason\":\"INSUFFICIENT_LIMIT\"}",
                Instant.now().minusSeconds(1)
        );
        outboxRepository.persist(event1);
        outboxRepository.persist(event2);

        relayScheduler.relay();

        assertThat(sink.received()).hasSize(2);

        Record<String, String> first = sink.received().get(0).getPayload();
        Record<String, String> second = sink.received().get(1).getPayload();

        assertThat(first.key()).isEqualTo(aggId1.toString());
        assertThat(first.value()).contains("AuthorizationRequested");

        assertThat(second.key()).isEqualTo(aggId2.toString());
        assertThat(second.value()).contains("AuthorizationDeclined");
        assertThat(second.value()).contains("INSUFFICIENT_LIMIT");
    }
}
