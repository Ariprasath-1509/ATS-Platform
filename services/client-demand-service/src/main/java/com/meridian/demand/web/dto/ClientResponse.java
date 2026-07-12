package com.meridian.demand.web.dto;

import com.meridian.demand.domain.Client;
import com.meridian.demand.domain.ClientAccountStatus;
import com.meridian.demand.domain.ClientApprovalStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ClientResponse(
        UUID id, String name, String accountCode, ClientAccountStatus accountStatus,
        ClientApprovalStatus approvalStatus, String billingModel, BigDecimal marginTargetPercent, Instant createdAt
) {
    public static ClientResponse from(Client c) {
        return new ClientResponse(c.getId(), c.getName(), c.getAccountCode(), c.getAccountStatus(),
                c.getApprovalStatus(), c.getBillingModel(), c.getMarginTargetPercent(), c.getCreatedAt());
    }
}
