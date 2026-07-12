package com.meridian.sourcing.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meridian.sourcing.domain.Candidate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);
    private static final String TOPIC = "candidate-created";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public EventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishCandidateCreated(Candidate candidate) {
        var event = new CandidateCreatedEvent(UUID.randomUUID(), candidate.getOrganizationId(), Instant.now(),
                candidate.getId(), candidate.getEmail(), candidate.getFirstName(), candidate.getLastName(),
                candidate.getPhone(), candidate.getResumeText(), candidate.getLocation(), candidate.getStatus().name());
        try {
            kafkaTemplate.send(TOPIC, candidate.getId().toString(), objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            log.warn("Failed to publish candidate-created event for {}: {}", candidate.getId(), e.getMessage());
        }
    }
}
