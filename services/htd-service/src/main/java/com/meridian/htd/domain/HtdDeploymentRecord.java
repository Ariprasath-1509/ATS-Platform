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
@Table(name = "htd_deployment_records")
public class HtdDeploymentRecord {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "profile_share_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID profileShareId;

    @Column(name = "client_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID clientId;

    @Column(name = "deployed_at", nullable = false)
    private Instant deployedAt;

    @Column(name = "billing_rate")
    private BigDecimal billingRate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeploymentStatus status = DeploymentStatus.ACTIVE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected HtdDeploymentRecord() {
    }

    public HtdDeploymentRecord(UUID organizationId, UUID profileShareId, UUID clientId, BigDecimal billingRate) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.profileShareId = profileShareId;
        this.clientId = clientId;
        this.billingRate = billingRate;
        this.deployedAt = Instant.now();
        this.status = DeploymentStatus.ACTIVE;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getProfileShareId() {
        return profileShareId;
    }

    public UUID getClientId() {
        return clientId;
    }

    public Instant getDeployedAt() {
        return deployedAt;
    }

    public BigDecimal getBillingRate() {
        return billingRate;
    }

    public DeploymentStatus getStatus() {
        return status;
    }

    public void setStatus(DeploymentStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
