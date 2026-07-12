package com.meridian.offer.web.dto;

import com.meridian.offer.domain.OnboardingTask;
import com.meridian.offer.domain.OnboardingTaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class OnboardingDtos {

    private OnboardingDtos() {
    }

    public record CreateTaskRequest(@NotNull UUID offerId, @NotBlank String taskType, @NotNull UUID ownerId, UUID approverId) {
    }

    public record UpdateTaskStatusRequest(@NotNull OnboardingTaskStatus status) {
    }

    public record UpdateTaskRequest(String taskType, UUID ownerId, UUID approverId) {
    }

    public record TaskResponse(UUID id, UUID offerId, String taskType, UUID ownerId, UUID approverId,
                                OnboardingTaskStatus status, Instant createdAt) {
        public static TaskResponse from(OnboardingTask t) {
            return new TaskResponse(t.getId(), t.getOfferId(), t.getTaskType(), t.getOwnerId(), t.getApproverId(), t.getStatus(), t.getCreatedAt());
        }
    }
}
