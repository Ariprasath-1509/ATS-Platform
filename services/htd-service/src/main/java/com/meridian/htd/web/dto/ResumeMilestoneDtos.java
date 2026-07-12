package com.meridian.htd.web.dto;

import com.meridian.htd.domain.HtdResumeMilestone;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class ResumeMilestoneDtos {

    private ResumeMilestoneDtos() {
    }

    public record CreateMilestoneRequest(@NotNull UUID batchResourceId, String notes) {
    }

    public record MilestoneResponse(UUID id, UUID batchResourceId, boolean finalized, Instant finalizedAt, String notes, Instant createdAt) {
        public static MilestoneResponse from(HtdResumeMilestone m) {
            return new MilestoneResponse(m.getId(), m.getBatchResourceId(), m.isFinalized(), m.getFinalizedAt(), m.getNotes(), m.getCreatedAt());
        }
    }
}
