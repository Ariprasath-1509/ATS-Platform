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
@Table(name = "htd_retrospectives")
public class HtdRetrospective {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "batch_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID batchId;

    @Column(name = "month_key", nullable = false)
    private String monthKey;

    private String summary;

    @Column(name = "created_by_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID createdById;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected HtdRetrospective() {
    }

    public HtdRetrospective(UUID organizationId, UUID batchId, String monthKey, String summary, UUID createdById) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.batchId = batchId;
        this.monthKey = monthKey;
        this.summary = summary;
        this.createdById = createdById;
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

    public String getMonthKey() {
        return monthKey;
    }

    public String getSummary() {
        return summary;
    }

    public UUID getCreatedById() {
        return createdById;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
