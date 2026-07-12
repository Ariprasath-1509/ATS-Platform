package com.meridian.demand.web.dto;

import com.meridian.demand.domain.RequisitionStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateRequisitionStatusRequest(@NotNull RequisitionStatus status) {
}
