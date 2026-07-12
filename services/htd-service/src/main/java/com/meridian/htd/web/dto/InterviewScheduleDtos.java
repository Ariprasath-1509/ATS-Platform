package com.meridian.htd.web.dto;

import com.meridian.htd.domain.HtdInterviewSchedule;
import com.meridian.htd.domain.InterviewScheduleStatus;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class InterviewScheduleDtos {

    private InterviewScheduleDtos() {
    }

    public record ScheduleInterviewRequest(@NotNull UUID profileShareId, @NotNull UUID clientId, @NotNull Instant scheduledAt) {
    }

    public record InterviewScheduleResponse(UUID id, UUID profileShareId, UUID clientId, Instant scheduledAt,
                                              InterviewScheduleStatus status, Instant createdAt) {
        public static InterviewScheduleResponse from(HtdInterviewSchedule s) {
            return new InterviewScheduleResponse(s.getId(), s.getProfileShareId(), s.getClientId(), s.getScheduledAt(), s.getStatus(), s.getCreatedAt());
        }
    }
}
