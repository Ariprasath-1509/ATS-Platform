package com.meridian.identity.web.dto;

import com.meridian.identity.domain.Organization;
import com.meridian.identity.domain.OrganizationStatus;
import com.meridian.identity.domain.PlanTier;

import java.time.Instant;
import java.util.UUID;

public record OrganizationResponse(
        UUID id,
        String name,
        String slug,
        PlanTier planTier,
        OrganizationStatus status,
        Instant createdAt
) {
    public static OrganizationResponse from(Organization org) {
        return new OrganizationResponse(org.getId(), org.getName(), org.getSlug(), org.getPlanTier(), org.getStatus(), org.getCreatedAt());
    }
}
