package com.meridian.performance.web.dto;

import com.meridian.performance.domain.Recognition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class RecognitionDtos {

    private RecognitionDtos() {
    }

    public record CreateRecognitionRequest(@NotNull UUID giverId, @NotNull UUID receiverId, UUID associateId,
                                            @NotBlank String message, Integer points) {
    }

    public record RecognitionResponse(UUID id, UUID giverId, UUID receiverId, UUID associateId, String message,
                                       int points, Instant createdAt) {
        public static RecognitionResponse from(Recognition r) {
            return new RecognitionResponse(r.getId(), r.getGiverId(), r.getReceiverId(), r.getAssociateId(),
                    r.getMessage(), r.getPoints(), r.getCreatedAt());
        }
    }
}
