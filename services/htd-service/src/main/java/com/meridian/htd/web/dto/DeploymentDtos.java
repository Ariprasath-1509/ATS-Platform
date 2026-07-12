package com.meridian.htd.web.dto;

import com.meridian.htd.domain.DeploymentStatus;
import com.meridian.htd.domain.HtdDeploymentRecord;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class DeploymentDtos {

    private DeploymentDtos() {
    }

    public record RecordDeploymentRequest(@NotNull UUID profileShareId, @NotNull UUID clientId, BigDecimal billingRate) {
    }

    public record DeploymentRecordResponse(UUID id, UUID profileShareId, UUID clientId, Instant deployedAt,
                                            BigDecimal billingRate, DeploymentStatus status, Instant createdAt) {
        public static DeploymentRecordResponse from(HtdDeploymentRecord r) {
            return new DeploymentRecordResponse(r.getId(), r.getProfileShareId(), r.getClientId(), r.getDeployedAt(),
                    r.getBillingRate(), r.getStatus(), r.getCreatedAt());
        }
    }
}
