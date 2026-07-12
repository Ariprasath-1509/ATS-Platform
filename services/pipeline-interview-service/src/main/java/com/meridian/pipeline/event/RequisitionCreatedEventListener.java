package com.meridian.pipeline.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meridian.pipeline.service.RequisitionClientMirrorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class RequisitionCreatedEventListener {

    private static final Logger log = LoggerFactory.getLogger(RequisitionCreatedEventListener.class);

    private final RequisitionClientMirrorService requisitionClientMirrorService;
    private final ObjectMapper objectMapper;

    public RequisitionCreatedEventListener(RequisitionClientMirrorService requisitionClientMirrorService, ObjectMapper objectMapper) {
        this.requisitionClientMirrorService = requisitionClientMirrorService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "requisition-created", groupId = "pipeline-interview-service")
    public void onRequisitionCreated(String payload) {
        try {
            var event = objectMapper.readValue(payload, RequisitionCreatedEvent.class);
            requisitionClientMirrorService.record(event.organizationId(), event.requisitionId(), event.clientId());
        } catch (Exception e) {
            log.warn("Failed to process requisition-created event: {}", e.getMessage());
        }
    }
}
