package com.meridian.htd.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meridian.htd.service.DemandClientMirrorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DemandRaisedEventListener {

    private static final Logger log = LoggerFactory.getLogger(DemandRaisedEventListener.class);

    private final DemandClientMirrorService demandClientMirrorService;
    private final ObjectMapper objectMapper;

    public DemandRaisedEventListener(DemandClientMirrorService demandClientMirrorService, ObjectMapper objectMapper) {
        this.demandClientMirrorService = demandClientMirrorService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "demand-raised", groupId = "htd-service")
    public void onDemandRaised(String payload) {
        try {
            var event = objectMapper.readValue(payload, DemandRaisedEvent.class);
            demandClientMirrorService.record(event.organizationId(), event.demandId(), event.clientId());
        } catch (Exception e) {
            log.warn("Failed to process demand-raised event: {}", e.getMessage());
        }
    }
}
