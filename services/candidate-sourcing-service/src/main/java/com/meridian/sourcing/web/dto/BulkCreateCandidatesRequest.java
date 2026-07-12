package com.meridian.sourcing.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BulkCreateCandidatesRequest(
        @NotNull @Valid @Size(min = 1, max = 50) List<BulkCandidateRow> candidates,
        boolean skipDuplicates
) {
}
