package com.meridian.pipeline.event;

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
    private static final String APPLICATION_CREATED_TOPIC = "application-created";
    private static final String INTERVIEW_COMPLETED_TOPIC = "interview-completed";
    private static final String APPLICATION_SCREENED_TOPIC = "application-screened";
    private static final String INTERVIEW_REJECTED_TOPIC = "interview-rejected";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public EventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishApplicationCreated(UUID organizationId, UUID applicationId, UUID candidateId, UUID requisitionId) {
        var event = new ApplicationCreatedEvent(UUID.randomUUID(), organizationId, Instant.now(), applicationId, candidateId, requisitionId);
        try {
            kafkaTemplate.send(APPLICATION_CREATED_TOPIC, applicationId.toString(), objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            log.warn("Failed to publish application-created event for {}: {}", applicationId, e.getMessage());
        }
    }

    public void publishInterviewCompleted(UUID organizationId, UUID interviewId, UUID applicationId, Integer candidateNps) {
        var event = new InterviewCompletedEvent(UUID.randomUUID(), organizationId, Instant.now(), interviewId, applicationId, candidateNps);
        try {
            kafkaTemplate.send(INTERVIEW_COMPLETED_TOPIC, interviewId.toString(), objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            log.warn("Failed to publish interview-completed event for {}: {}", interviewId, e.getMessage());
        }
    }

    public void publishApplicationScreened(UUID organizationId, UUID applicationId, UUID candidateId, int matchScore) {
        var event = new ApplicationScreenedEvent(UUID.randomUUID(), organizationId, Instant.now(), applicationId, candidateId, matchScore);
        try {
            kafkaTemplate.send(APPLICATION_SCREENED_TOPIC, applicationId.toString(), objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            log.warn("Failed to publish application-screened event for {}: {}", applicationId, e.getMessage());
        }
    }

    public void publishInterviewRejected(UUID organizationId, UUID applicationId, UUID interviewId, Integer round, UUID recipientId) {
        var event = new InterviewRejectedEvent(UUID.randomUUID(), organizationId, Instant.now(), applicationId, interviewId, round, recipientId);
        try {
            kafkaTemplate.send(INTERVIEW_REJECTED_TOPIC, interviewId.toString(), objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            log.warn("Failed to publish interview-rejected event for {}: {}", interviewId, e.getMessage());
        }
    }
}
