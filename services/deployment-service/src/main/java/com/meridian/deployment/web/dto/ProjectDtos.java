package com.meridian.deployment.web.dto;

import com.meridian.deployment.domain.Project;
import com.meridian.deployment.domain.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class ProjectDtos {

    private ProjectDtos() {
    }

    public record CreateProjectRequest(@NotBlank String code, @NotBlank String name, @NotNull UUID clientId,
                                        LocalDate startDate, LocalDate endDate, String skillsNeeded) {
    }

    public record ProjectResponse(UUID id, String code, String name, UUID clientId, ProjectStatus status,
                                   LocalDate startDate, LocalDate endDate, String skillsNeeded, Instant createdAt) {
        public static ProjectResponse from(Project p) {
            return new ProjectResponse(p.getId(), p.getCode(), p.getName(), p.getClientId(), p.getStatus(),
                    p.getStartDate(), p.getEndDate(), p.getSkillsNeeded(), p.getCreatedAt());
        }
    }
}
