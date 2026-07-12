package com.meridian.identity.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Published to the {@code user-provisioned} Kafka topic. {@code recipientId}
 * is the new user's own {@code keycloak_id} — this is a welcome notification
 * addressed to the person who was just created, not to whoever provisioned them.
 */
public record UserProvisionedEvent(
        UUID eventId,
        UUID organizationId,
        Instant occurredAt,
        UUID recipientId,
        String email,
        String displayName,
        String role
) {
}
