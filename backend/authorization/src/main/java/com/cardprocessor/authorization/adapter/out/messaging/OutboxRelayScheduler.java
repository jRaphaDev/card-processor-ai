package com.cardprocessor.authorization.adapter.out.messaging;

import com.cardprocessor.authorization.adapter.out.persistence.OutboxEventEntity;
import com.cardprocessor.authorization.adapter.out.persistence.OutboxPanacheRepository;
import io.quarkus.scheduler.Scheduled;
import io.smallrye.reactive.messaging.kafka.Record;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.jboss.logging.Logger;

import java.time.Instant;
import java.util.List;

/**
 * Outbox relay scheduler — polls the outbox_events table for unpublished events
 * and publishes them to the Kafka topic {@code authorization-events}.
 *
 * Uses a scheduled job (every 500ms) to achieve near real-time delivery while
 * maintaining the at-least-once guarantee of the transactional outbox pattern.
 */
@ApplicationScoped
public class OutboxRelayScheduler {

    private static final Logger LOG = Logger.getLogger(OutboxRelayScheduler.class);
    private static final int BATCH_SIZE = 50;

    private final OutboxPanacheRepository outboxRepository;
    private final Emitter<Record<String, String>> emitter;

    @Inject
    public OutboxRelayScheduler(
            OutboxPanacheRepository outboxRepository,
            @Channel("authorization-events-out") Emitter<Record<String, String>> emitter) {
        this.outboxRepository = outboxRepository;
        this.emitter = emitter;
    }

    @Scheduled(every = "0.5s", identity = "outbox-relay", concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    @Transactional
    public void relay() {
        List<OutboxEventEntity> unpublished = outboxRepository.findUnpublished(BATCH_SIZE);
        if (unpublished.isEmpty()) {
            return;
        }

        LOG.debugf("Relaying %d outbox events to Kafka", unpublished.size());

        for (OutboxEventEntity event : unpublished) {
            String key = event.getAggregateId().toString();
            String value = buildEnvelope(event);

            emitter.send(Record.of(key, value));

            event.setPublished(true);
            event.setPublishedAt(Instant.now());
        }

        LOG.infof("Relayed %d events to authorization-events topic", unpublished.size());
    }

    /**
     * Wraps the outbox event payload in a CloudEvents-inspired envelope.
     */
    private String buildEnvelope(OutboxEventEntity event) {
        return String.format(
                "{\"eventId\":\"%s\",\"eventType\":\"%s\",\"version\":1,"
                        + "\"occurredAt\":\"%s\",\"aggregateType\":\"%s\","
                        + "\"aggregateId\":\"%s\",\"payload\":%s}",
                event.getId(),
                event.getEventType(),
                event.getOccurredAt(),
                event.getAggregateType(),
                event.getAggregateId(),
                event.getPayload()
        );
    }
}
