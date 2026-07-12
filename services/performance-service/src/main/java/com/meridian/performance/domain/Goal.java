package com.meridian.performance.domain;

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
@Table(name = "goals")
public class Goal {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "associate_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID associateId;

    @Column(name = "client_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID clientId;

    @Column(name = "owner_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID ownerId;

    @Column(nullable = false)
    private String title;

    @Column
    private String description;

    @Column(nullable = false)
    private int progress;

    @Column(nullable = false)
    private String quarter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GoalStatus status;

    @Column(name = "kpi_type")
    private String kpiType;

    @Column
    private BigDecimal weight;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "approved_by_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID approvedById;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Goal() {
    }

    public Goal(UUID organizationId, UUID associateId, UUID clientId, UUID ownerId, String title, String description,
                String quarter, String kpiType, BigDecimal weight) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.associateId = associateId;
        this.clientId = clientId;
        this.ownerId = ownerId;
        this.title = title;
        this.description = description;
        this.progress = 0;
        this.quarter = quarter;
        this.status = GoalStatus.ACTIVE;
        this.kpiType = kpiType;
        this.weight = weight;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getAssociateId() {
        return associateId;
    }

    public UUID getClientId() {
        return clientId;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public String getQuarter() {
        return quarter;
    }

    public GoalStatus getStatus() {
        return status;
    }

    public void setStatus(GoalStatus status) {
        this.status = status;
    }

    public String getKpiType() {
        return kpiType;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public Instant getApprovedAt() {
        return approvedAt;
    }

    public UUID getApprovedById() {
        return approvedById;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
