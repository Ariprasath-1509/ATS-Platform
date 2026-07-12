package com.meridian.offer.domain;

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
@Table(name = "bgv_checks")
public class BgvCheck {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "bgv_case_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID bgvCaseId;

    @Enumerated(EnumType.STRING)
    @Column(name = "check_type", nullable = false)
    private BgvCheckType checkType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BgvCheckStatus status = BgvCheckStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected BgvCheck() {
    }

    public BgvCheck(UUID organizationId, UUID bgvCaseId, BgvCheckType checkType) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.bgvCaseId = bgvCaseId;
        this.checkType = checkType;
        this.status = BgvCheckStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getBgvCaseId() {
        return bgvCaseId;
    }

    public BgvCheckType getCheckType() {
        return checkType;
    }

    public BgvCheckStatus getStatus() {
        return status;
    }

    public void setStatus(BgvCheckStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
