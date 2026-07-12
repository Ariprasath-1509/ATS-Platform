package com.meridian.demand.web.dto;

import java.util.UUID;

public record UpdateRequisitionRequest(
        UUID hiringManagerId,
        String jdText,
        UUID costCenterId,
        UUID roleTaxonomyId
) {
}
