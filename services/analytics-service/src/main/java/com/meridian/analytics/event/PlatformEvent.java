package com.meridian.analytics.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Every event on the platform starts with this same prefix (see each
 * producer's own event record). analytics-service only needs the org and the
 * timestamp to bucket a count — the event type comes from which Kafka topic
 * the message arrived on, not a payload field — so one shared minimal shape
 * covers all five listeners instead of five near-duplicate mirrors. Jackson
 * ignores the producer-specific fields it doesn't ask for.
 */
public record PlatformEvent(UUID eventId, UUID organizationId, Instant occurredAt) {
}
