package com.meridian.htd.web.dto;

import com.meridian.htd.domain.HtdBatchResource;
import com.meridian.htd.domain.HtdResourceStage;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class BatchResourceDtos {

    private BatchResourceDtos() {
    }

    public record AssignResourceRequest(@NotNull UUID candidateId) {
    }

    public record UpdateStageRequest(@NotNull HtdResourceStage stage) {
    }

    public record AssignScrumTeamRequest(@NotNull UUID scrumTeamId) {
    }

    public record BatchResourceResponse(UUID id, UUID batchId, UUID candidateId, HtdResourceStage stage,
                                         UUID scrumTeamId, Instant createdAt) {
        public static BatchResourceResponse from(HtdBatchResource r) {
            return new BatchResourceResponse(r.getId(), r.getBatchId(), r.getCandidateId(), r.getStage(), r.getScrumTeamId(), r.getCreatedAt());
        }
    }
}
