package com.meridian.htd.web.dto;

import com.meridian.htd.domain.ActionItemStatus;
import com.meridian.htd.domain.HtdRetrospectiveActionItem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class ActionItemDtos {

    private ActionItemDtos() {
    }

    public record CreateActionItemRequest(@NotBlank String description, @NotNull UUID ownerId, LocalDate dueDate) {
    }

    public record UpdateActionItemStatusRequest(@NotNull ActionItemStatus status) {
    }

    public record ActionItemResponse(UUID id, UUID retrospectiveId, String description, UUID ownerId,
                                      ActionItemStatus status, LocalDate dueDate, Instant createdAt) {
        public static ActionItemResponse from(HtdRetrospectiveActionItem item) {
            return new ActionItemResponse(item.getId(), item.getRetrospectiveId(), item.getDescription(), item.getOwnerId(),
                    item.getStatus(), item.getDueDate(), item.getCreatedAt());
        }
    }
}
