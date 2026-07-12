package com.meridian.offer.web.dto;

import com.meridian.offer.domain.Offer;
import com.meridian.offer.domain.OfferStatus;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class OfferDtos {

    private OfferDtos() {
    }

    public record CreateOfferRequest(
            @NotNull UUID applicationId, @NotNull UUID candidateId, @NotNull BigDecimal ctcFixed,
            BigDecimal ctcVariable, @NotNull BigDecimal bandMin, @NotNull BigDecimal bandMax, @NotNull UUID createdById
    ) {
    }

    public record UpdateOfferRequest(
            BigDecimal ctcFixed, BigDecimal ctcVariable, BigDecimal bandMin, BigDecimal bandMax, UUID approverId
    ) {
    }

    public record OfferResponse(
            UUID id, UUID applicationId, UUID candidateId, BigDecimal ctcFixed, BigDecimal ctcVariable,
            BigDecimal bandMin, BigDecimal bandMax, BigDecimal compaRatio, boolean bandBreach,
            OfferStatus status, UUID createdById, Instant createdAt
    ) {
        public static OfferResponse from(Offer o) {
            return new OfferResponse(o.getId(), o.getApplicationId(), o.getCandidateId(), o.getCtcFixed(), o.getCtcVariable(),
                    o.getBandMin(), o.getBandMax(), o.getCompaRatio(), o.isBandBreach(), o.getStatus(), o.getCreatedById(), o.getCreatedAt());
        }
    }
}
