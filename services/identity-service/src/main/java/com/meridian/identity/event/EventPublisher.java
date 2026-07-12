package com.meridian.identity.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

/**
 * Kafka replaces the pilot's Redis job queue, which the original audit found
 * silently dropped work when enabled — a message here isn't gone until a
 * consumer group explicitly commits its offset, so a down consumer just
 * means the topic backs up, not that the event vanished.
 */
@Component
public class EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);
    private static final String TOPIC = "user-provisioned";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public EventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishUserProvisioned(UUID organizationId, UUID recipientId, String email, String displayName, String role) {
        var event = new UserProvisionedEvent(UUID.randomUUID(), organizationId, Instant.now(), recipientId, email, displayName, role);
        try {
            kafkaTemplate.send(TOPIC, recipientId.toString(), objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            // Provisioning itself already succeeded (Keycloak + local row) --
            // a notification-publish failure shouldn't roll that back or
            // surface as an error to the caller, only get logged.
            log.warn("Failed to publish user-provisioned event for {}: {}", recipientId, e.getMessage());
        }
    }
}
