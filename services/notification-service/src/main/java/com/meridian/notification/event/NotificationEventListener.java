package com.meridian.notification.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meridian.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * One listener per producer topic. A message isn't gone until this consumer
 * group commits its offset after successful processing — if this service is
 * down, events queue in the topic rather than silently vanishing the way the
 * pilot's Redis-backed job queue did.
 */
@Component
public class NotificationEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public NotificationEventListener(NotificationService notificationService, ObjectMapper objectMapper) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "user-provisioned", groupId = "notification-service")
    public void onUserProvisioned(String payload) {
        try {
            var event = objectMapper.readValue(payload, UserProvisionedEvent.class);
            String message = "Welcome, " + event.displayName() + "! Your account was created with the " + event.role() + " role.";
            notificationService.create(event.organizationId(), event.recipientId(), "USER_PROVISIONED", message);
            notificationService.recordUserRole(event.recipientId(), event.organizationId(), event.role());
        } catch (Exception e) {
            log.warn("Failed to process user-provisioned event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "offer-accepted", groupId = "notification-service")
    public void onOfferAccepted(String payload) {
        try {
            var event = objectMapper.readValue(payload, OfferAcceptedEvent.class);
            String message = "Offer " + event.offerId() + " (CTC " + event.ctcFixed() + ") was accepted by candidate " + event.candidateId() + ".";
            notificationService.create(event.organizationId(), event.recipientId(), "OFFER_ACCEPTED", message);
            notificationService.createForRole(event.organizationId(), "HR_ADMIN", "OFFER_ACCEPTED", message);
        } catch (Exception e) {
            log.warn("Failed to process offer-accepted event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "resource-deployed", groupId = "notification-service")
    public void onResourceDeployed(String payload) {
        try {
            var event = objectMapper.readValue(payload, ResourceDeployedEvent.class);
            String message = "Candidate " + event.candidateId() + " was deployed to client " + event.clientId() + ".";
            notificationService.create(event.organizationId(), event.recipientId(), "RESOURCE_DEPLOYED", message);
        } catch (Exception e) {
            log.warn("Failed to process resource-deployed event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "requirement-assigned", groupId = "notification-service")
    public void onRequirementAssigned(String payload) {
        try {
            var event = objectMapper.readValue(payload, RequirementAssignedEvent.class);
            String message = "You were assigned to requirement " + event.demandCode() + ".";
            if (event.rcManagerId() != null) {
                notificationService.create(event.organizationId(), event.rcManagerId(), "REQUIREMENT_ASSIGNED", message);
            }
            if (event.rcLeadId() != null) {
                notificationService.create(event.organizationId(), event.rcLeadId(), "REQUIREMENT_ASSIGNED", message);
            }
        } catch (Exception e) {
            log.warn("Failed to process requirement-assigned event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "requisition-created", groupId = "notification-service")
    public void onRequisitionCreated(String payload) {
        try {
            var event = objectMapper.readValue(payload, RequisitionCreatedEvent.class);
            if (event.hiringManagerId() == null) return;
            String message = "The ATS pipeline has started for requisition " + event.requisitionId() + ".";
            notificationService.create(event.organizationId(), event.hiringManagerId(), "REQUISITION_CREATED", message);
        } catch (Exception e) {
            log.warn("Failed to process requisition-created event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "interview-rejected", groupId = "notification-service")
    public void onInterviewRejected(String payload) {
        try {
            var event = objectMapper.readValue(payload, InterviewRejectedEvent.class);
            String message = "Candidate for application " + event.applicationId() + " was rejected after round " + event.round() + ".";
            notificationService.create(event.organizationId(), event.recipientId(), "INTERVIEW_REJECTED", message);
        } catch (Exception e) {
            log.warn("Failed to process interview-rejected event: {}", e.getMessage());
        }
    }
}
