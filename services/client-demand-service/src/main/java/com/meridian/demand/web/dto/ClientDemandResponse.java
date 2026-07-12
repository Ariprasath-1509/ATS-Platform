package com.meridian.demand.web.dto;

import com.meridian.demand.domain.AtsStage;
import com.meridian.demand.domain.ClientDemand;
import com.meridian.demand.domain.DemandStatus;

import java.time.Instant;
import java.util.UUID;

public record ClientDemandResponse(
        UUID id, String demandCode, UUID clientId, UUID projectId, DemandStatus status, AtsStage atsStage,
        UUID assignedRcManagerId, UUID assignedRcLeadId, UUID raisedById, Instant createdAt
) {
    public static ClientDemandResponse from(ClientDemand d) {
        return new ClientDemandResponse(d.getId(), d.getDemandCode(), d.getClientId(), d.getProjectId(), d.getStatus(),
                d.getAtsStage(), d.getAssignedRcManagerId(), d.getAssignedRcLeadId(), d.getRaisedById(), d.getCreatedAt());
    }
}
