package com.meridian.pipeline.event;

import java.time.Instant;
import java.util.UUID;

/** Mirrors client-demand-service's event of the same name — no shared library, the intentional copy-pattern used throughout the platform. */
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
