package com.meridian.demand.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignTeamRequest(@NotNull UUID rcManagerId, UUID rcLeadId) {
}
