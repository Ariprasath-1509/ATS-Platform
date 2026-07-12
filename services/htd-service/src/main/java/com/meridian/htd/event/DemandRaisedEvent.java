package com.meridian.htd.event;

import java.time.Instant;
import java.util.UUID;

/** Local mirror of client-demand-service's {@code demand-raised} event shape — only the fields this consumer needs. */
public record DemandRaisedEvent(
        UUID eventId,
        UUID organizationId,
        Instant occurredAt,
        UUID demandId,
        UUID clientId
) {
}
