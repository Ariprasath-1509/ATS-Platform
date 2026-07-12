package com.meridian.htd.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "htd_batch_resources")
public class HtdBatchResource {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "batch_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID batchId;

    @Column(name = "candidate_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID candidateId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HtdResourceStage stage = HtdResourceStage.ONBOARDING;

    @Column(name = "scrum_team_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID scrumTeamId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected HtdBatchResource() {
    }

    public HtdBatchResource(UUID organizationId, UUID batchId, UUID candidateId) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.batchId = batchId;
        this.candidateId = candidateId;
        this.stage = HtdResourceStage.ONBOARDING;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getBatchId() {
        return batchId;
    }

    public UUID getCandidateId() {
        return candidateId;
    }

    public HtdResourceStage getStage() {
        return stage;
    }

    public void setStage(HtdResourceStage stage) {
        this.stage = stage;
    }

    public UUID getScrumTeamId() {
        return scrumTeamId;
    }

    public void setScrumTeamId(UUID scrumTeamId) {
        this.scrumTeamId = scrumTeamId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
