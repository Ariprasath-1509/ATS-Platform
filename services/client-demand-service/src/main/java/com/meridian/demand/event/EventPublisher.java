package com.meridian.demand.event;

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
    private static final String DEMAND_RAISED_TOPIC = "demand-raised";
    private static final String REQUIREMENT_ASSIGNED_TOPIC = "requirement-assigned";
    private static final String REQUISITION_CREATED_TOPIC = "requisition-created";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public EventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishDemandRaised(UUID organizationId, UUID demandId, UUID clientId) {
        var event = new DemandRaisedEvent(UUID.randomUUID(), organizationId, Instant.now(), demandId, clientId);
        try {
            kafkaTemplate.send(DEMAND_RAISED_TOPIC, demandId.toString(), objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            log.warn("Failed to publish demand-raised event for {}: {}", demandId, e.getMessage());
        }
    }

    public void publishRequirementAssigned(UUID organizationId, UUID demandId, String demandCode, UUID rcManagerId, UUID rcLeadId) {
        var event = new RequirementAssignedEvent(UUID.randomUUID(), organizationId, Instant.now(), demandId, demandCode, rcManagerId, rcLeadId);
        try {
            kafkaTemplate.send(REQUIREMENT_ASSIGNED_TOPIC, demandId.toString(), objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            log.warn("Failed to publish requirement-assigned event for {}: {}", demandId, e.getMessage());
        }
    }

    public void publishRequisitionCreated(UUID organizationId, UUID demandId, UUID requisitionId, UUID hiringManagerId, UUID clientId) {
        var event = new RequisitionCreatedEvent(UUID.randomUUID(), organizationId, Instant.now(), demandId, requisitionId, hiringManagerId, clientId);
        try {
            kafkaTemplate.send(REQUISITION_CREATED_TOPIC, requisitionId.toString(), objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            log.warn("Failed to publish requisition-created event for {}: {}", requisitionId, e.getMessage());
        }
    }
}
