package com.meridian.demand.event;

import java.time.Instant;
import java.util.UUID;

/** Published to the {@code requisition-created} Kafka topic. */
public record RequisitionCreatedEvent(
        UUID eventId,
        UUID organizationId,
        Instant occurredAt,
        UUID demandId,
        UUID requisitionId,
        UUID hiringManagerId,
        UUID clientId
) {
}
