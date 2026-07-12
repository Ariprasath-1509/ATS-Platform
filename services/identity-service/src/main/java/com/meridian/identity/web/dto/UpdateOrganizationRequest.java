package com.meridian.identity.web.dto;

import com.meridian.identity.domain.OrganizationStatus;
import com.meridian.identity.domain.PlanTier;

public record UpdateOrganizationRequest(
        String name,
        PlanTier planTier,
        OrganizationStatus status
) {
}
