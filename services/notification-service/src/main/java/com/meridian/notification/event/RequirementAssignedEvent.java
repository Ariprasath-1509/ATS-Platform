package com.meridian.notification.event;

import java.time.Instant;
import java.util.UUID;

/** Mirrors client-demand-service's event of the same name — no shared library, the intentional copy-pattern used throughout the platform. */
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
