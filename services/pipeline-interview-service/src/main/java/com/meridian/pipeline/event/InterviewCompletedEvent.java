package com.meridian.pipeline.event;

import java.time.Instant;
import java.util.UUID;

public record InterviewCompletedEvent(
        UUID eventId,
        UUID organizationId,
        Instant occurredAt,
        UUID interviewId,
        UUID applicationId,
        Integer candidateNps
) {
}
