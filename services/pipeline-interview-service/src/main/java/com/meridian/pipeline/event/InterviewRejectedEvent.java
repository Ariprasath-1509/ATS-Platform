package com.meridian.pipeline.event;

import java.time.Instant;
import java.util.UUID;

/** Published to the {@code interview-rejected} Kafka topic. {@code recipientId} is the application's submittedById. */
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
