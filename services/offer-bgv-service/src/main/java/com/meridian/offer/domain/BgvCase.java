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
@Table(name = "bgv_cases")
public class BgvCase {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "offer_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID offerId;

    private String vendor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BgvCaseStatus status = BgvCaseStatus.INITIATED;

    @Column(name = "report_rating")
    private String reportRating;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected BgvCase() {
    }

    public BgvCase(UUID organizationId, UUID offerId, String vendor) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.offerId = offerId;
        this.vendor = vendor;
        this.status = BgvCaseStatus.INITIATED;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getOfferId() {
        return offerId;
    }

    public String getVendor() {
        return vendor;
    }

    public BgvCaseStatus getStatus() {
        return status;
    }

    public void setStatus(BgvCaseStatus status) {
        this.status = status;
    }

    public String getReportRating() {
        return reportRating;
    }

    public void setReportRating(String reportRating) {
        this.reportRating = reportRating;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
