package com.meridian.analytics.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meridian.analytics.service.EventCountService;
import com.meridian.analytics.service.HireQualityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * One listener method per funnel stage. Each just deserializes the shared
 * {@link PlatformEvent} prefix and increments the (org, event type, day)
 * bucket the topic name identifies — see EventCountService for the actual
 * upsert. Try/catch-log per message, same as every other consumer on the
 * platform, so one bad message doesn't wedge the listener thread.
 */
@Component
public class AnalyticsEventListener {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsEventListener.class);

    private final EventCountService eventCountService;
    private final HireQualityService hireQualityService;
    private final ObjectMapper objectMapper;

    public AnalyticsEventListener(EventCountService eventCountService, HireQualityService hireQualityService, ObjectMapper objectMapper) {
        this.eventCountService = eventCountService;
        this.hireQualityService = hireQualityService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "candidate-created", groupId = "analytics-service")
    public void onCandidateCreated(String payload) {
        record(payload, "candidate-created");
    }

    @KafkaListener(topics = "application-created", groupId = "analytics-service")
    public void onApplicationCreated(String payload) {
        record(payload, "application-created");
    }

    @KafkaListener(topics = "interview-completed", groupId = "analytics-service")
    public void onInterviewCompleted(String payload) {
        record(payload, "interview-completed");
    }

    @KafkaListener(topics = "offer-accepted", groupId = "analytics-service")
    public void onOfferAccepted(String payload) {
        record(payload, "offer-accepted");
        try {
            var event = objectMapper.readValue(payload, OfferAcceptedEvent.class);
            hireQualityService.recordAcceptedOffer(event.organizationId(), event.offerId(), event.ctcFixed(), event.occurredAt());
        } catch (Exception e) {
            log.warn("Failed to mirror offer-accepted event for cost-per-hire: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "resource-deployed", groupId = "analytics-service")
    public void onResourceDeployed(String payload) {
        record(payload, "resource-deployed");
    }

    @KafkaListener(topics = "application-screened", groupId = "analytics-service")
    public void onApplicationScreened(String payload) {
        try {
            var event = objectMapper.readValue(payload, ApplicationScreenedEvent.class);
            hireQualityService.recordScreening(event.organizationId(), event.applicationId(), event.matchScore(), event.occurredAt());
        } catch (Exception e) {
            log.warn("Failed to process application-screened event: {}", e.getMessage());
        }
    }

    private void record(String payload, String eventType) {
        try {
            var event = objectMapper.readValue(payload, PlatformEvent.class);
            eventCountService.increment(event.organizationId(), eventType, event.occurredAt());
        } catch (Exception e) {
            log.warn("Failed to process {} event: {}", eventType, e.getMessage());
        }
    }
}
