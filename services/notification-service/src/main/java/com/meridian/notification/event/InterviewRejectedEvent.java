package com.meridian.notification.event;

import java.time.Instant;
import java.util.UUID;

/** Mirrors pipeline-interview-service's event of the same name — no shared library, the intentional copy-pattern used throughout the platform. */
public record InterviewRejectedEvent(
        UUID eventId,
        UUID organizationId,
        Instant occurredAt,
        UUID applicationId,
        UUID interviewId,
        Integer round,
        UUID recipientId
) {
}
