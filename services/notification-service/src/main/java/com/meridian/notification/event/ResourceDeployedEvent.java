package com.meridian.notification.event;

import java.time.Instant;
import java.util.UUID;

/** Mirrors htd-service's event of the same name. */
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
