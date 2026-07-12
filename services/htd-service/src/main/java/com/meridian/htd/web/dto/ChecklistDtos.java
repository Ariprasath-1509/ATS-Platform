package com.meridian.htd.web.dto;

import com.meridian.htd.domain.HtdOnboardingChecklistItem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class ChecklistDtos {

    private ChecklistDtos() {
    }

    public record CreateChecklistItemRequest(@NotNull UUID batchResourceId, @NotBlank String itemName) {
    }

    public record ChecklistItemResponse(UUID id, UUID batchResourceId, String itemName, boolean complete,
                                         Instant completedAt, Instant createdAt) {
        public static ChecklistItemResponse from(HtdOnboardingChecklistItem item) {
            return new ChecklistItemResponse(item.getId(), item.getBatchResourceId(), item.getItemName(),
                    item.isComplete(), item.getCompletedAt(), item.getCreatedAt());
        }
    }
}
