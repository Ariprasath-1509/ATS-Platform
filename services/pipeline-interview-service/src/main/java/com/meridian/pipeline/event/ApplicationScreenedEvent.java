package com.meridian.pipeline.event;

import java.time.Instant;
import java.util.UUID;

/** Published to the {@code application-screened} Kafka topic. */
public record ApplicationScreenedEvent(
        UUID eventId,
        UUID organizationId,
        Instant occurredAt,
        UUID applicationId,
        UUID candidateId,
        int matchScore
) {
}
