package com.meridian.search.event;

import java.time.Instant;
import java.util.UUID;

/** Mirrors candidate-sourcing-service's event of the same name. */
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
