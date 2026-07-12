package com.meridian.htd.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);
    private static final String TOPIC = "resource-deployed";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public EventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishResourceDeployed(UUID organizationId, UUID recipientId, UUID batchResourceId, UUID candidateId, UUID clientId) {
        var event = new ResourceDeployedEvent(UUID.randomUUID(), organizationId, Instant.now(), recipientId, batchResourceId, candidateId, clientId);
        try {
            kafkaTemplate.send(TOPIC, recipientId.toString(), objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            log.warn("Failed to publish resource-deployed event for {}: {}", batchResourceId, e.getMessage());
        }
    }
}
