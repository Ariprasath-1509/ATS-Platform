package com.meridian.pipeline.web.dto;

import com.meridian.pipeline.domain.Interview;
import com.meridian.pipeline.domain.InterviewOutcome;
import com.meridian.pipeline.domain.InterviewStatus;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class InterviewDtos {

    private InterviewDtos() {
    }

    public record ScheduleInterviewRequest(
            @NotNull UUID applicationId, @NotNull Integer round, @NotNull UUID panelistId,
            @NotNull Instant scheduledAt, Integer durationMinutes
    ) {
    }

    public record CompleteInterviewRequest(@NotNull InterviewOutcome outcome, @NotNull UUID actorId, String scorecardNotes, Integer candidateNps) {
    }

    public record UpdateInterviewRequest(Instant scheduledAt, UUID panelistId) {
    }

    public record InterviewResponse(
            UUID id, UUID applicationId, Integer round, UUID panelistId, Instant scheduledAt,
            Integer durationMinutes, InterviewStatus status, String scorecardNotes, Integer candidateNps, Instant createdAt
    ) {
        public static InterviewResponse from(Interview i) {
            return new InterviewResponse(i.getId(), i.getApplicationId(), i.getRound(), i.getPanelistId(), i.getScheduledAt(),
                    i.getDurationMinutes(), i.getStatus(), i.getScorecardNotes(), i.getCandidateNps(), i.getCreatedAt());
        }
    }
}
