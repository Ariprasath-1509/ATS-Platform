package com.meridian.sourcing.event;

import java.time.Instant;
import java.util.UUID;

public record CandidateCreatedEvent(
        UUID eventId,
        UUID organizationId,
        Instant occurredAt,
        UUID candidateId,
        String email,
        String firstName,
        String lastName,
        String phone,
        String resumeText,
        String location,
        String status
) {
}
