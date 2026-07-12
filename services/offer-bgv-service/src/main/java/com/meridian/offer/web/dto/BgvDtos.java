package com.meridian.offer.web.dto;

import com.meridian.offer.domain.BgvCase;
import com.meridian.offer.domain.BgvCaseStatus;
import com.meridian.offer.domain.BgvCheck;
import com.meridian.offer.domain.BgvCheckStatus;
import com.meridian.offer.domain.BgvCheckType;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class BgvDtos {

    private BgvDtos() {
    }

    public record UpdateCheckStatusRequest(@NotNull BgvCheckStatus status) {
    }

    public record BgvCheckResponse(UUID id, BgvCheckType checkType, BgvCheckStatus status, Instant createdAt) {
        public static BgvCheckResponse from(BgvCheck c) {
            return new BgvCheckResponse(c.getId(), c.getCheckType(), c.getStatus(), c.getCreatedAt());
        }
    }

    public record BgvCaseResponse(UUID id, UUID offerId, String vendor, BgvCaseStatus status,
                                   String reportRating, Instant createdAt, List<BgvCheckResponse> checks) {
        public static BgvCaseResponse from(BgvCase bgvCase, List<BgvCheck> checks) {
            return new BgvCaseResponse(bgvCase.getId(), bgvCase.getOfferId(), bgvCase.getVendor(), bgvCase.getStatus(),
                    bgvCase.getReportRating(), bgvCase.getCreatedAt(), checks.stream().map(BgvCheckResponse::from).toList());
        }
    }
}
