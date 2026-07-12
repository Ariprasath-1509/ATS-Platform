package com.meridian.demand.web.dto;

import com.meridian.demand.domain.ClientAccountStatus;
import com.meridian.demand.domain.ClientApprovalStatus;

import java.math.BigDecimal;

public record UpdateClientRequest(
        String name,
        String accountCode,
        ClientAccountStatus accountStatus,
        ClientApprovalStatus approvalStatus,
        String billingModel,
        BigDecimal marginTargetPercent
) {
}
