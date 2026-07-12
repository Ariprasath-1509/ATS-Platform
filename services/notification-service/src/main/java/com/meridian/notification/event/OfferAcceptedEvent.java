package com.meridian.notification.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Mirrors offer-bgv-service's event of the same name. */
public record OfferAcceptedEvent(
        UUID eventId,
        UUID organizationId,
        Instant occurredAt,
        UUID recipientId,
        UUID offerId,
        UUID candidateId,
        BigDecimal ctcFixed
) {
}
