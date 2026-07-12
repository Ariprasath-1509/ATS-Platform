package com.meridian.pipeline.web.dto;

import com.meridian.pipeline.domain.Application;
import com.meridian.pipeline.domain.ApplicationHistory;
import com.meridian.pipeline.domain.ApplicationStatus;
import com.meridian.pipeline.domain.ClientReviewStatus;
import com.meridian.pipeline.domain.PipelineStage;
import com.meridian.pipeline.service.ScreeningService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class ApplicationDtos {

    private ApplicationDtos() {
    }

    public record SubmitApplicationRequest(@NotNull UUID candidateId, @NotNull UUID requisitionId, @NotNull UUID submittedById) {
    }

    public record UpdateStatusRequest(@NotNull ApplicationStatus status, @NotNull UUID actorId) {
    }

    public record ShareWithClientRequest(@NotNull UUID sharedById) {
    }

    public record ClientFeedbackRequest(@NotNull ClientReviewStatus outcome, String notes, @NotNull UUID actorId) {
    }

    public record ApplicationResponse(
            UUID id, UUID candidateId, UUID requisitionId, ApplicationStatus status,
            PipelineStage pipelineStage, UUID submittedById, Instant createdAt,
            Integer matchScore, String matchVerdict, Instant screenedAt,
            UUID clientId, ClientReviewStatus clientReviewStatus, Instant sharedWithClientAt, UUID sharedById,
            Instant clientFeedbackAt, UUID clientFeedbackById, String clientFeedbackNotes
    ) {
        public static ApplicationResponse from(Application a) {
            return new ApplicationResponse(a.getId(), a.getCandidateId(), a.getRequisitionId(), a.getStatus(),
                    a.getPipelineStage(), a.getSubmittedById(), a.getCreatedAt(),
                    a.getMatchScore(), a.getMatchVerdict(), a.getScreenedAt(),
                    a.getClientId(), a.getClientReviewStatus(), a.getSharedWithClientAt(), a.getSharedById(),
                    a.getClientFeedbackAt(), a.getClientFeedbackById(), a.getClientFeedbackNotes());
        }
    }

    public record ScreenApplicationRequest(@NotBlank String resumeText, @NotBlank String jdText) {
    }

    public record ScreeningResultResponse(int matchScore, String verdict, List<String> strengths, List<String> gaps) {
        public static ScreeningResultResponse from(ScreeningService.ScreeningResult r) {
            return new ScreeningResultResponse(r.matchScore(), r.verdict(), r.strengths(), r.gaps());
        }
    }

    public record ApplicationHistoryResponse(
            UUID id, ApplicationStatus fromStatus, ApplicationStatus toStatus, UUID actorId, Instant occurredAt
    ) {
        public static ApplicationHistoryResponse from(ApplicationHistory h) {
            return new ApplicationHistoryResponse(h.getId(), h.getFromStatus(), h.getToStatus(), h.getActorId(), h.getOccurredAt());
        }
    }
}
