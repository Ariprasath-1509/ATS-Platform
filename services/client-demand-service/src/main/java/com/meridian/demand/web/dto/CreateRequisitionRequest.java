package com.meridian.demand.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateRequisitionRequest(
        @NotNull UUID clientDemandId,
        UUID costCenterId,
        UUID roleTaxonomyId,
        UUID hiringManagerId,
        @NotNull UUID createdById,
        String jdText
) {
}
