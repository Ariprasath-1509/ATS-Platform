package com.meridian.deployment.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meridian.deployment.service.AssociateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Seeds the associate registry from the two real signals that already exist
 * on the platform — no producer changes needed. Neither offer-bgv-service nor
 * htd-service publishes an "onboarding complete" event, so these are the two
 * closest real triggers for "this person is now a working associate."
 */
@Component
public class AssociateEventListener {

    private static final Logger log = LoggerFactory.getLogger(AssociateEventListener.class);

    private final AssociateService associateService;
    private final ObjectMapper objectMapper;

    public AssociateEventListener(AssociateService associateService, ObjectMapper objectMapper) {
        this.associateService = associateService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "offer-accepted", groupId = "deployment-service")
    public void onOfferAccepted(String payload) {
        try {
            var event = objectMapper.readValue(payload, OfferAcceptedEvent.class);
            associateService.upsertFromOffer(event.organizationId(), event.candidateId());
        } catch (Exception e) {
            log.warn("Failed to process offer-accepted event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "resource-deployed", groupId = "deployment-service")
    public void onResourceDeployed(String payload) {
        try {
            var event = objectMapper.readValue(payload, ResourceDeployedEvent.class);
            associateService.upsertFromDeployment(event.organizationId(), event.candidateId());
        } catch (Exception e) {
            log.warn("Failed to process resource-deployed event: {}", e.getMessage());
        }
    }
}
