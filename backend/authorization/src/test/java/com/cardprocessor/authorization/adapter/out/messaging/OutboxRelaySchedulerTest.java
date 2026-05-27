package com.cardprocessor.authorization.adapter.out.messaging;

import com.cardprocessor.authorization.adapter.out.persistence.OutboxEventEntity;
import com.cardprocessor.authorization.adapter.out.persistence.OutboxPanacheRepository;
import io.smallrye.reactive.messaging.kafka.Record;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OutboxRelaySchedulerTest {

    private OutboxPanacheRepository outboxRepository;
    private Emitter<Record<String, String>> emitter;
    private OutboxRelayScheduler relay;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        outboxRepository = mock(OutboxPanacheRepository.class);
        emitter = mock(Emitter.class);
        relay = new OutboxRelayScheduler(outboxRepository, emitter);
    }

    @Test
    void relay_shouldDoNothingWhenNoUnpublishedEvents() {
        when(outboxRepository.findUnpublished(50)).thenReturn(List.of());

        relay.relay();

        verify(emitter, never()).send(any(Record.class));
    }

    @Test
    void relay_shouldSendEventToKafkaAndMarkPublished() {
        UUID aggregateId = UUID.randomUUID();
        OutboxEventEntity event = createEvent(aggregateId, "AuthorizationApproved",
                "{\"authorizationId\":\"" + aggregateId + "\",\"amount\":\"100.00\",\"currency\":\"BRL\"}");

        when(outboxRepository.findUnpublished(50)).thenReturn(List.of(event));

        relay.relay();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Record<String, String>> captor = ArgumentCaptor.forClass(Record.class);
        verify(emitter).send(captor.capture());

        Record<String, String> sent = captor.getValue();
        assertThat(sent.key()).isEqualTo(aggregateId.toString());
        assertThat(sent.value()).contains("AuthorizationApproved");
        assertThat(sent.value()).contains(aggregateId.toString());
        assertThat(sent.value()).contains("\"payload\":");

        assertThat(event.isPublished()).isTrue();
        assertThat(event.getPublishedAt()).isNotNull();
    }

    @Test
    void relay_shouldSendMultipleEventsInOrder() {
        UUID aggId1 = UUID.randomUUID();
        UUID aggId2 = UUID.randomUUID();
        OutboxEventEntity event1 = createEvent(aggId1, "AuthorizationRequested",
                "{\"authorizationId\":\"" + aggId1 + "\"}");
        OutboxEventEntity event2 = createEvent(aggId2, "AuthorizationDeclined",
                "{\"authorizationId\":\"" + aggId2 + "\",\"reason\":\"CARD_INACTIVE\"}");

        when(outboxRepository.findUnpublished(50)).thenReturn(List.of(event1, event2));

        relay.relay();

        verify(emitter, times(2)).send(any(Record.class));

        assertThat(event1.isPublished()).isTrue();
        assertThat(event2.isPublished()).isTrue();
    }

    @Test
    void relay_shouldUseAggregateIdAsKafkaKey() {
        UUID aggregateId = UUID.randomUUID();
        OutboxEventEntity event = createEvent(aggregateId, "AuthorizationRequested",
                "{\"authorizationId\":\"" + aggregateId + "\"}");

        when(outboxRepository.findUnpublished(50)).thenReturn(List.of(event));

        relay.relay();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Record<String, String>> captor = ArgumentCaptor.forClass(Record.class);
        verify(emitter).send(captor.capture());

        assertThat(captor.getValue().key()).isEqualTo(aggregateId.toString());
    }

    @Test
    void relay_shouldBuildCloudEventsEnvelope() {
        UUID eventId = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        Instant occurredAt = Instant.parse("2025-01-15T10:30:00Z");

        OutboxEventEntity event = new OutboxEventEntity(
                eventId, "Authorization", aggregateId,
                "AuthorizationApproved",
                "{\"authorizationId\":\"" + aggregateId + "\",\"amount\":\"50.00\",\"currency\":\"BRL\"}",
                occurredAt
        );

        when(outboxRepository.findUnpublished(50)).thenReturn(List.of(event));

        relay.relay();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Record<String, String>> captor = ArgumentCaptor.forClass(Record.class);
        verify(emitter).send(captor.capture());

        String envelope = captor.getValue().value();
        assertThat(envelope).contains("\"eventId\":\"" + eventId + "\"");
        assertThat(envelope).contains("\"eventType\":\"AuthorizationApproved\"");
        assertThat(envelope).contains("\"version\":1");
        assertThat(envelope).contains("\"occurredAt\":\"" + occurredAt + "\"");
        assertThat(envelope).contains("\"aggregateType\":\"Authorization\"");
        assertThat(envelope).contains("\"aggregateId\":\"" + aggregateId + "\"");
        assertThat(envelope).contains("\"payload\":{");
    }

    @Test
    void relay_shouldSetPublishedAtTimestamp() {
        UUID aggregateId = UUID.randomUUID();
        OutboxEventEntity event = createEvent(aggregateId, "AuthorizationApproved",
                "{\"authorizationId\":\"" + aggregateId + "\"}");

        Instant before = Instant.now();
        when(outboxRepository.findUnpublished(50)).thenReturn(List.of(event));

        relay.relay();

        assertThat(event.getPublishedAt()).isAfterOrEqualTo(before);
        assertThat(event.getPublishedAt()).isBeforeOrEqualTo(Instant.now());
    }

    private OutboxEventEntity createEvent(UUID aggregateId, String eventType, String payload) {
        return new OutboxEventEntity(
                UUID.randomUUID(),
                "Authorization",
                aggregateId,
                eventType,
                payload,
                Instant.now()
        );
    }
}
