package com.meridian.htd.web.dto;

import com.meridian.htd.domain.HtdInterviewEvaluation;
import com.meridian.htd.domain.InterviewRecommendation;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class InterviewEvaluationDtos {

    private InterviewEvaluationDtos() {
    }

    public record RecordEvaluationRequest(@NotNull UUID batchResourceId, @NotNull Integer round, @NotNull UUID evaluatorId,
                                           BigDecimal score, String feedback, InterviewRecommendation recommendation) {
    }

    public record EvaluationResponse(UUID id, UUID batchResourceId, Integer round, UUID evaluatorId, BigDecimal score,
                                      String feedback, InterviewRecommendation recommendation, Instant createdAt) {
        public static EvaluationResponse from(HtdInterviewEvaluation e) {
            return new EvaluationResponse(e.getId(), e.getBatchResourceId(), e.getRound(), e.getEvaluatorId(),
                    e.getScore(), e.getFeedback(), e.getRecommendation(), e.getCreatedAt());
        }
    }
}
