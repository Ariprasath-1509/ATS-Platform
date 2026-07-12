package com.meridian.offer.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Published to the {@code offer-accepted} Kafka topic. {@code recipientId} is the offer's creator (the RC/hiring manager who extended it). */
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
