package com.meridian.offer.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Component
public class EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);
    private static final String TOPIC = "offer-accepted";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public EventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishOfferAccepted(UUID organizationId, UUID recipientId, UUID offerId, UUID candidateId, BigDecimal ctcFixed) {
        var event = new OfferAcceptedEvent(UUID.randomUUID(), organizationId, Instant.now(), recipientId, offerId, candidateId, ctcFixed);
        try {
            kafkaTemplate.send(TOPIC, recipientId.toString(), objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            log.warn("Failed to publish offer-accepted event for offer {}: {}", offerId, e.getMessage());
        }
    }
}
