package com.meridian.demand.web.dto;

import com.meridian.demand.domain.CostCenter;
import com.meridian.demand.domain.Project;
import com.meridian.demand.domain.RoleTaxonomy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** Small, low-ceremony request/response pairs for the three supporting lookup entities. */
public final class LookupDtos {

    private LookupDtos() {
    }

    public record CreateCostCenterRequest(@NotBlank String name, @NotBlank String code) {
    }

    public record UpdateCostCenterRequest(String name, String code) {
    }

    public record CostCenterResponse(UUID id, String name, String code) {
        public static CostCenterResponse from(CostCenter c) {
            return new CostCenterResponse(c.getId(), c.getName(), c.getCode());
        }
    }

    public record CreateProjectRequest(@NotNull UUID clientId, @NotBlank String name) {
    }

    public record UpdateProjectRequest(String name) {
    }

    public record ProjectResponse(UUID id, UUID clientId, String name) {
        public static ProjectResponse from(Project p) {
            return new ProjectResponse(p.getId(), p.getClientId(), p.getName());
        }
    }

    public record CreateRoleTaxonomyRequest(@NotBlank String title) {
    }

    public record UpdateRoleTaxonomyRequest(String title) {
    }

    public record RoleTaxonomyResponse(UUID id, String title, Integer version) {
        public static RoleTaxonomyResponse from(RoleTaxonomy rt) {
            return new RoleTaxonomyResponse(rt.getId(), rt.getTitle(), rt.getVersion());
        }
    }
}
