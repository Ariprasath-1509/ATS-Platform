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
@Table(name = "htd_rfd_resources")
public class HtdRfdResource {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "batch_resource_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID batchResourceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RfdResourceStatus status = RfdResourceStatus.AVAILABLE;

    @Column(name = "skill_summary")
    private String skillSummary;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected HtdRfdResource() {
    }

    public HtdRfdResource(UUID organizationId, UUID batchResourceId, String skillSummary) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.batchResourceId = batchResourceId;
        this.skillSummary = skillSummary;
        this.status = RfdResourceStatus.AVAILABLE;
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

    public RfdResourceStatus getStatus() {
        return status;
    }

    public void setStatus(RfdResourceStatus status) {
        this.status = status;
    }

    public String getSkillSummary() {
        return skillSummary;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
