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
@Table(name = "htd_profile_shares")
public class HtdProfileShare {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "rfd_resource_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID rfdResourceId;

    @Column(name = "demand_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID demandId;

    @Column(name = "client_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID clientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileShareStatus status = ProfileShareStatus.SHARED;

    @Column(name = "shared_at", nullable = false)
    private Instant sharedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected HtdProfileShare() {
    }

    public HtdProfileShare(UUID organizationId, UUID rfdResourceId, UUID demandId, UUID clientId) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.rfdResourceId = rfdResourceId;
        this.demandId = demandId;
        this.clientId = clientId;
        this.status = ProfileShareStatus.SHARED;
        this.sharedAt = Instant.now();
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getRfdResourceId() {
        return rfdResourceId;
    }

    public UUID getDemandId() {
        return demandId;
    }

    public UUID getClientId() {
        return clientId;
    }

    public ProfileShareStatus getStatus() {
        return status;
    }

    public void setStatus(ProfileShareStatus status) {
        this.status = status;
    }

    public Instant getSharedAt() {
        return sharedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
