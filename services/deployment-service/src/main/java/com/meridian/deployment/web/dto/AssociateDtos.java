package com.meridian.deployment.web.dto;

import com.meridian.deployment.domain.Associate;
import com.meridian.deployment.domain.AssociateStatus;

import java.time.Instant;
import java.util.UUID;

public final class AssociateDtos {

    private AssociateDtos() {
    }

    public record AssociateResponse(UUID id, UUID organizationId, UUID candidateId, AssociateStatus status,
                                     Instant benchSince, boolean billable, Instant joinedAt, Instant createdAt) {
        public static AssociateResponse from(Associate a) {
            return new AssociateResponse(a.getId(), a.getOrganizationId(), a.getCandidateId(), a.getStatus(),
                    a.getBenchSince(), a.isBillable(), a.getJoinedAt(), a.getCreatedAt());
        }
    }
}
