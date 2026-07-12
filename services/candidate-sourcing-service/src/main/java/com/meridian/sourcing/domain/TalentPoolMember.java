package com.meridian.sourcing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "talent_pool_members")
public class TalentPoolMember {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "pool_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID poolId;

    @Column(name = "candidate_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID candidateId;

    @Column(name = "added_at", nullable = false, updatable = false)
    private Instant addedAt;

    protected TalentPoolMember() {
    }

    public TalentPoolMember(UUID organizationId, UUID poolId, UUID candidateId) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.poolId = poolId;
        this.candidateId = candidateId;
        this.addedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getPoolId() {
        return poolId;
    }

    public UUID getCandidateId() {
        return candidateId;
    }

    public Instant getAddedAt() {
        return addedAt;
    }
}
