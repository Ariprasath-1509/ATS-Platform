package com.meridian.demand.web.dto;

import com.meridian.demand.domain.Requisition;
import com.meridian.demand.domain.RequisitionStatus;

import java.time.Instant;
import java.util.UUID;

public record RequisitionResponse(
        UUID id, UUID clientDemandId, UUID costCenterId, UUID roleTaxonomyId, UUID hiringManagerId,
        UUID createdById, Integer approvalLevel, RequisitionStatus status, String jdText, Instant createdAt
) {
    public static RequisitionResponse from(Requisition r) {
        return new RequisitionResponse(r.getId(), r.getClientDemandId(), r.getCostCenterId(), r.getRoleTaxonomyId(),
                r.getHiringManagerId(), r.getCreatedById(), r.getApprovalLevel(), r.getStatus(), r.getJdText(), r.getCreatedAt());
    }
}
