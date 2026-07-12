package com.meridian.deployment.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Local mirror of offer-bgv-service's {@code offer-accepted} event shape — only the fields this consumer needs. */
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
