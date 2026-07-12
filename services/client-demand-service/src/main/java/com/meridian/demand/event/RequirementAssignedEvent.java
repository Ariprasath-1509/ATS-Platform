package com.meridian.demand.event;

import java.time.Instant;
import java.util.UUID;

/** Published to the {@code requirement-assigned} Kafka topic. Either assignee id may be null. */
public record RequirementAssignedEvent(
        UUID eventId,
        UUID organizationId,
        Instant occurredAt,
        UUID demandId,
        String demandCode,
        UUID rcManagerId,
        UUID rcLeadId
) {
}
