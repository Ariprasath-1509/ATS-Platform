package com.meridian.analytics.event;

import java.time.Instant;
import java.util.UUID;

/** Local mirror of pipeline-interview-service's {@code application-screened} event shape — only the fields this consumer needs. */
public record ApplicationScreenedEvent(
        UUID eventId,
        UUID organizationId,
        Instant occurredAt,
        UUID applicationId,
        UUID candidateId,
        int matchScore
) {
}
