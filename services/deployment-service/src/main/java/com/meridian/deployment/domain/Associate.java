package com.meridian.deployment.domain;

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

/**
 * The general "this person is now a working, staffable associate" registry —
 * populated entirely from Kafka ({@code offer-accepted}, {@code resource-deployed}),
 * never created directly via a REST call. See {@link com.meridian.deployment.service.AssociateService}.
 */
@Entity
@Table(name = "associates")
public class Associate {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "candidate_id", nullable = false, unique = true)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID candidateId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssociateStatus status;

    @Column(name = "bench_since")
    private Instant benchSince;

    @Column(nullable = false)
    private boolean billable;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Associate() {
    }

    public Associate(UUID organizationId, UUID candidateId, AssociateStatus status, Instant benchSince, boolean billable) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.candidateId = candidateId;
        this.status = status;
        this.benchSince = benchSince;
        this.billable = billable;
        this.joinedAt = Instant.now();
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getCandidateId() {
        return candidateId;
    }

    public AssociateStatus getStatus() {
        return status;
    }

    public void setStatus(AssociateStatus status) {
        this.status = status;
    }

    public Instant getBenchSince() {
        return benchSince;
    }

    public void setBenchSince(Instant benchSince) {
        this.benchSince = benchSince;
    }

    public boolean isBillable() {
        return billable;
    }

    public void setBillable(boolean billable) {
        this.billable = billable;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
