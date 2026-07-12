package com.meridian.pipeline.event;

import java.time.Instant;
import java.util.UUID;

public record ApplicationCreatedEvent(
        UUID eventId,
        UUID organizationId,
        Instant occurredAt,
        UUID applicationId,
        UUID candidateId,
        UUID requisitionId
) {
}
