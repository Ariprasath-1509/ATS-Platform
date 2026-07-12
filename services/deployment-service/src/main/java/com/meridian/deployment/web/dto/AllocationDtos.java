package com.meridian.deployment.web.dto;

import com.meridian.deployment.domain.ProjectAllocation;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class AllocationDtos {

    private AllocationDtos() {
    }

    public record CreateAllocationRequest(@NotNull UUID associateId, @NotNull UUID projectId, BigDecimal allocationPercent,
                                           Boolean billable, BigDecimal billingRate, BigDecimal costRate,
                                           BigDecimal utilizationTarget, UUID approvedById, String notes) {
    }

    public record UpdateAllocationRequest(BigDecimal allocationPercent, LocalDate endDate, Boolean billable, String notes) {
    }

    public record AllocationResponse(UUID id, UUID associateId, UUID projectId, BigDecimal allocationPercent,
                                      LocalDate startDate, LocalDate effectiveDate, LocalDate endDate, boolean billable,
                                      BigDecimal billingRate, BigDecimal costRate, BigDecimal utilizationTarget,
                                      Instant clientApprovedAt, UUID approvedById, String notes, Instant createdAt) {
        public static AllocationResponse from(ProjectAllocation a) {
            return new AllocationResponse(a.getId(), a.getAssociateId(), a.getProjectId(), a.getAllocationPercent(),
                    a.getStartDate(), a.getEffectiveDate(), a.getEndDate(), a.isBillable(), a.getBillingRate(),
                    a.getCostRate(), a.getUtilizationTarget(), a.getClientApprovedAt(), a.getApprovedById(),
                    a.getNotes(), a.getCreatedAt());
        }
    }
}
