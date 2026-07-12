package com.meridian.demand.web.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record CreateClientRequest(
        @NotBlank String name,
        @NotBlank String accountCode,
        String billingModel,
        BigDecimal marginTargetPercent
) {
}
