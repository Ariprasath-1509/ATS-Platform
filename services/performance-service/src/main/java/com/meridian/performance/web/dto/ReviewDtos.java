package com.meridian.performance.web.dto;

import com.meridian.performance.domain.PerformanceReview;
import com.meridian.performance.domain.ReviewStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class ReviewDtos {

    private ReviewDtos() {
    }

    public record CreateReviewRequest(@NotNull UUID associateId, UUID clientId, @NotBlank String cycle,
                                       BigDecimal rating, BigDecimal peerScore, BigDecimal managerScore, BigDecimal clientNps,
                                       BigDecimal selfScore, String calibrationBand, Boolean pipRequired,
                                       LocalDate reviewPeriodStart, LocalDate reviewPeriodEnd, String comments) {
    }

    public record ReviewResponse(UUID id, UUID associateId, UUID clientId, String cycle, ReviewStatus status,
                                  BigDecimal rating, BigDecimal peerScore, BigDecimal managerScore, BigDecimal clientNps,
                                  BigDecimal selfScore, String calibrationBand, boolean pipRequired,
                                  LocalDate reviewPeriodStart, LocalDate reviewPeriodEnd, Instant managerSignOffAt,
                                  Instant clientSignOffAt, UUID signedOffById, String comments, Instant createdAt, Instant updatedAt) {
        public static ReviewResponse from(PerformanceReview r) {
            return new ReviewResponse(r.getId(), r.getAssociateId(), r.getClientId(), r.getCycle(), r.getStatus(),
                    r.getRating(), r.getPeerScore(), r.getManagerScore(), r.getClientNps(), r.getSelfScore(),
                    r.getCalibrationBand(), r.isPipRequired(), r.getReviewPeriodStart(), r.getReviewPeriodEnd(),
                    r.getManagerSignOffAt(), r.getClientSignOffAt(), r.getSignedOffById(), r.getComments(),
                    r.getCreatedAt(), r.getUpdatedAt());
        }
    }
}
