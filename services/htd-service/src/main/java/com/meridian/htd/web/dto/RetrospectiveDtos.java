package com.meridian.htd.web.dto;

import com.meridian.htd.domain.HtdRetrospective;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.Instant;
import java.util.UUID;

public final class RetrospectiveDtos {

    private RetrospectiveDtos() {
    }

    public record CreateRetrospectiveRequest(
            @NotNull UUID batchId,
            @NotBlank @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "monthKey must be YYYY-MM") String monthKey,
            String summary,
            @NotNull UUID createdById
    ) {
    }

    public record RetrospectiveResponse(UUID id, UUID batchId, String monthKey, String summary, UUID createdById, Instant createdAt) {
        public static RetrospectiveResponse from(HtdRetrospective r) {
            return new RetrospectiveResponse(r.getId(), r.getBatchId(), r.getMonthKey(), r.getSummary(), r.getCreatedById(), r.getCreatedAt());
        }
    }
}
