package com.meridian.htd.web.dto;

import com.meridian.htd.domain.HtdMockEvaluation;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class MockEvaluationDtos {

    private MockEvaluationDtos() {
    }

    public record RecordMockEvaluationRequest(@NotNull UUID batchResourceId, @NotNull Integer mockNumber,
                                                @NotNull UUID evaluatorId, BigDecimal score, String feedback) {
    }

    public record MockEvaluationResponse(UUID id, UUID batchResourceId, Integer mockNumber, UUID evaluatorId,
                                          BigDecimal score, String feedback, Instant createdAt) {
        public static MockEvaluationResponse from(HtdMockEvaluation e) {
            return new MockEvaluationResponse(e.getId(), e.getBatchResourceId(), e.getMockNumber(), e.getEvaluatorId(),
                    e.getScore(), e.getFeedback(), e.getCreatedAt());
        }
    }
}
