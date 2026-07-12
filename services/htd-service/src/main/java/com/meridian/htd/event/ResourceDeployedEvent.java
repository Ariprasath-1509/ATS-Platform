package com.meridian.htd.event;

import java.time.Instant;
import java.util.UUID;

/** Published to the {@code resource-deployed} Kafka topic. {@code recipientId} is the batch's RC manager. */
public record ResourceDeployedEvent(
        UUID eventId,
        UUID organizationId,
        Instant occurredAt,
        UUID recipientId,
        UUID batchResourceId,
        UUID candidateId,
        UUID clientId
) {
}
