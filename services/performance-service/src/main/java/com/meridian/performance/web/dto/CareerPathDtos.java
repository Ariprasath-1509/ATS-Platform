package com.meridian.performance.web.dto;

import com.meridian.performance.domain.CareerPath;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class CareerPathDtos {

    private CareerPathDtos() {
    }

    public record CreateCareerPathRequest(@NotNull UUID associateId, @NotBlank String targetRole, String skillGaps) {
    }

    public record UpdateCareerPathRequest(Integer progress, String skillGaps) {
    }

    public record CareerPathResponse(UUID id, UUID associateId, String targetRole, String skillGaps, int progress,
                                      Instant updatedAt, Instant createdAt) {
        public static CareerPathResponse from(CareerPath c) {
            return new CareerPathResponse(c.getId(), c.getAssociateId(), c.getTargetRole(), c.getSkillGaps(),
                    c.getProgress(), c.getUpdatedAt(), c.getCreatedAt());
        }
    }
}
