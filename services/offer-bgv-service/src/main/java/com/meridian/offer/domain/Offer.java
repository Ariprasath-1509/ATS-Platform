package com.meridian.offer.domain;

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
@Table(name = "offers")
public class Offer {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "application_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID applicationId;

    @Column(name = "candidate_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID candidateId;

    @Column(name = "ctc_fixed", nullable = false)
    private BigDecimal ctcFixed;

    @Column(name = "ctc_variable")
    private BigDecimal ctcVariable;

    @Column(name = "band_min", nullable = false)
    private BigDecimal bandMin;

    @Column(name = "band_max", nullable = false)
    private BigDecimal bandMax;

    @Column(name = "compa_ratio", nullable = false)
    private BigDecimal compaRatio;

    @Column(name = "is_band_breach", nullable = false)
    private boolean bandBreach;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OfferStatus status = OfferStatus.DRAFT;

    @Column(name = "created_by_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID createdById;

    @Column(name = "approver_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID approverId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Offer() {
    }

    public Offer(UUID organizationId, UUID applicationId, UUID candidateId, BigDecimal ctcFixed, BigDecimal ctcVariable,
                 BigDecimal bandMin, BigDecimal bandMax, BigDecimal compaRatio, boolean bandBreach, UUID createdById) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.applicationId = applicationId;
        this.candidateId = candidateId;
        this.ctcFixed = ctcFixed;
        this.ctcVariable = ctcVariable;
        this.bandMin = bandMin;
        this.bandMax = bandMax;
        this.compaRatio = compaRatio;
        this.bandBreach = bandBreach;
        this.createdById = createdById;
        this.status = OfferStatus.DRAFT;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getApplicationId() {
        return applicationId;
    }

    public UUID getCandidateId() {
        return candidateId;
    }

    public BigDecimal getCtcFixed() {
        return ctcFixed;
    }

    public void setCtcFixed(BigDecimal ctcFixed) {
        this.ctcFixed = ctcFixed;
    }

    public BigDecimal getCtcVariable() {
        return ctcVariable;
    }

    public void setCtcVariable(BigDecimal ctcVariable) {
        this.ctcVariable = ctcVariable;
    }

    public BigDecimal getBandMin() {
        return bandMin;
    }

    public void setBandMin(BigDecimal bandMin) {
        this.bandMin = bandMin;
    }

    public BigDecimal getBandMax() {
        return bandMax;
    }

    public void setBandMax(BigDecimal bandMax) {
        this.bandMax = bandMax;
    }

    public BigDecimal getCompaRatio() {
        return compaRatio;
    }

    public void setCompaRatio(BigDecimal compaRatio) {
        this.compaRatio = compaRatio;
    }

    public boolean isBandBreach() {
        return bandBreach;
    }

    public void setBandBreach(boolean bandBreach) {
        this.bandBreach = bandBreach;
    }

    public OfferStatus getStatus() {
        return status;
    }

    public void setStatus(OfferStatus status) {
        this.status = status;
    }

    public UUID getCreatedById() {
        return createdById;
    }

    public UUID getApproverId() {
        return approverId;
    }

    public void setApproverId(UUID approverId) {
        this.approverId = approverId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
