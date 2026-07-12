package com.meridian.htd.web.dto;

import com.meridian.htd.domain.HtdBatch;
import com.meridian.htd.domain.HtdBatchStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class BatchDtos {

    private BatchDtos() {
    }

    public record CreateBatchRequest(@NotBlank String batchCode, @NotNull UUID rcManagerId, @NotNull UUID mentorId, LocalDate startDate) {
    }

    public record UpdateBatchStatusRequest(@NotNull HtdBatchStatus status) {
    }

    public record BatchResponse(UUID id, String batchCode, UUID rcManagerId, UUID mentorId,
                                 HtdBatchStatus status, LocalDate startDate, Instant createdAt) {
        public static BatchResponse from(HtdBatch b) {
            return new BatchResponse(b.getId(), b.getBatchCode(), b.getRcManagerId(), b.getMentorId(),
                    b.getStatus(), b.getStartDate(), b.getCreatedAt());
        }
    }
}
