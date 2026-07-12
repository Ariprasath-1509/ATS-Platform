package com.meridian.deployment.event;

import java.time.Instant;
import java.util.UUID;

/** Local mirror of htd-service's {@code resource-deployed} event shape — only the fields this consumer needs. */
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
