package com.meridian.performance.web.dto;

import com.meridian.performance.domain.Goal;
import com.meridian.performance.domain.GoalStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class GoalDtos {

    private GoalDtos() {
    }

    public record CreateGoalRequest(UUID associateId, UUID clientId, @NotNull UUID ownerId, @NotBlank String title,
                                     String description, @NotBlank String quarter, String kpiType, BigDecimal weight) {
    }

    public record UpdateGoalRequest(Integer progress, GoalStatus status) {
    }

    public record GoalResponse(UUID id, UUID associateId, UUID clientId, UUID ownerId, String title, String description,
                                int progress, String quarter, GoalStatus status, String kpiType, BigDecimal weight,
                                Instant approvedAt, UUID approvedById, Instant createdAt) {
        public static GoalResponse from(Goal g) {
            return new GoalResponse(g.getId(), g.getAssociateId(), g.getClientId(), g.getOwnerId(), g.getTitle(),
                    g.getDescription(), g.getProgress(), g.getQuarter(), g.getStatus(), g.getKpiType(), g.getWeight(),
                    g.getApprovedAt(), g.getApprovedById(), g.getCreatedAt());
        }
    }
}
