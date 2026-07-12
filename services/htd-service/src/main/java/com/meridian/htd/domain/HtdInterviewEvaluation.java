package com.meridian.htd.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "htd_interview_evaluations")
public class HtdInterviewEvaluation {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "batch_resource_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID batchResourceId;

    @Column(nullable = false)
    private Integer round;

    @Column(name = "evaluator_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID evaluatorId;

    private BigDecimal score;

    private String feedback;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InterviewRecommendation recommendation = InterviewRecommendation.HOLD;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected HtdInterviewEvaluation() {
    }

    public HtdInterviewEvaluation(UUID organizationId, UUID batchResourceId, Integer round, UUID evaluatorId,
                                   BigDecimal score, String feedback, InterviewRecommendation recommendation) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.batchResourceId = batchResourceId;
        this.round = round;
        this.evaluatorId = evaluatorId;
        this.score = score;
        this.feedback = feedback;
        this.recommendation = recommendation != null ? recommendation : InterviewRecommendation.HOLD;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getBatchResourceId() {
        return batchResourceId;
    }

    public Integer getRound() {
        return round;
    }

    public UUID getEvaluatorId() {
        return evaluatorId;
    }

    public BigDecimal getScore() {
        return score;
    }

    public String getFeedback() {
        return feedback;
    }

    public InterviewRecommendation getRecommendation() {
        return recommendation;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
