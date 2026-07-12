package com.meridian.htd.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "htd_resume_milestones")
public class HtdResumeMilestone {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "batch_resource_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID batchResourceId;

    @Column(name = "is_finalized", nullable = false)
    private boolean finalized = false;

    @Column(name = "finalized_at")
    private Instant finalizedAt;

    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected HtdResumeMilestone() {
    }

    public HtdResumeMilestone(UUID organizationId, UUID batchResourceId, String notes) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.batchResourceId = batchResourceId;
        this.notes = notes;
        this.finalized = false;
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

    public boolean isFinalized() {
        return finalized;
    }

    public void markFinalized() {
        this.finalized = true;
        this.finalizedAt = Instant.now();
    }

    public Instant getFinalizedAt() {
        return finalizedAt;
    }

    public String getNotes() {
        return notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
