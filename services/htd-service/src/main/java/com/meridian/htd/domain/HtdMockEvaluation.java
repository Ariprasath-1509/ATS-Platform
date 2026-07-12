package com.meridian.htd.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "htd_mock_evaluations")
public class HtdMockEvaluation {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "batch_resource_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID batchResourceId;

    @Column(name = "mock_number", nullable = false)
    private Integer mockNumber;

    @Column(name = "evaluator_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID evaluatorId;

    private BigDecimal score;

    private String feedback;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected HtdMockEvaluation() {
    }

    public HtdMockEvaluation(UUID organizationId, UUID batchResourceId, Integer mockNumber, UUID evaluatorId,
                              BigDecimal score, String feedback) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.batchResourceId = batchResourceId;
        this.mockNumber = mockNumber;
        this.evaluatorId = evaluatorId;
        this.score = score;
        this.feedback = feedback;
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

    public Integer getMockNumber() {
        return mockNumber;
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

    public Instant getCreatedAt() {
        return createdAt;
    }
}
