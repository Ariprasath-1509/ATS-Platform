package com.meridian.notification.event;

import java.time.Instant;
import java.util.UUID;

/** Mirrors identity-service's event of the same name — no shared library, this is the intentional copy-pattern used throughout the platform. */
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
