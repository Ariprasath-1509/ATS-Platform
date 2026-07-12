package com.meridian.htd.web.dto;

import com.meridian.htd.domain.HtdScrumTeam;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class ScrumTeamDtos {

    private ScrumTeamDtos() {
    }

    public record CreateScrumTeamRequest(@NotNull UUID batchId, @NotBlank String name) {
    }

    public record ScrumTeamResponse(UUID id, UUID batchId, String name, Instant createdAt) {
        public static ScrumTeamResponse from(HtdScrumTeam t) {
            return new ScrumTeamResponse(t.getId(), t.getBatchId(), t.getName(), t.getCreatedAt());
        }
    }
}
