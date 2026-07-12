package com.meridian.identity.web.dto;

import com.meridian.identity.domain.PlanTier;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateOrganizationRequest(
        @NotBlank String name,
        @NotBlank @Pattern(regexp = "^[a-z0-9-]{2,100}$", message = "slug must be lowercase alphanumeric with hyphens") String slug,
        @NotNull PlanTier planTier
) {
}
