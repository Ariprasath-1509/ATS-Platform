package com.meridian.demand.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** {@code clientId} is optional: CLIENT-scoped callers omit it and the server derives it from their own token. */
public record RaiseDemandRequest(
        @NotBlank String demandCode,
        UUID clientId,
        UUID projectId,
        @NotNull UUID raisedById
) {
}
