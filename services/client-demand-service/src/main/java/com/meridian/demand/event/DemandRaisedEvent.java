package com.meridian.demand.event;

import java.time.Instant;
import java.util.UUID;

/** Published to the {@code demand-raised} Kafka topic. {@code clientId} is immutable after creation. */
public record DemandRaisedEvent(
        UUID eventId,
        UUID organizationId,
        Instant occurredAt,
        UUID demandId,
        UUID clientId
) {
}
