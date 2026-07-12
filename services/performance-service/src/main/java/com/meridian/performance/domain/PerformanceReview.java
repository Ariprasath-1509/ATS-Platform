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
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "performance_reviews")
public class PerformanceReview {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "associate_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID associateId;

    @Column(name = "client_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID clientId;

    @Column(nullable = false)
    private String cycle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReviewStatus status;

    @Column
    private BigDecimal rating;

    @Column(name = "peer_score")
    private BigDecimal peerScore;

    @Column(name = "manager_score")
    private BigDecimal managerScore;

    @Column(name = "client_nps")
    private BigDecimal clientNps;

    @Column(name = "self_score")
    private BigDecimal selfScore;

    @Column(name = "calibration_band")
    private String calibrationBand;

    @Column(name = "pip_required", nullable = false)
    private boolean pipRequired;

    @Column(name = "review_period_start")
    private LocalDate reviewPeriodStart;

    @Column(name = "review_period_end")
    private LocalDate reviewPeriodEnd;

    @Column(name = "manager_sign_off_at")
    private Instant managerSignOffAt;

    @Column(name = "client_sign_off_at")
    private Instant clientSignOffAt;

    @Column(name = "signed_off_by_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID signedOffById;

    @Column
    private String comments;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected PerformanceReview() {
    }

    public PerformanceReview(UUID organizationId, UUID associateId, UUID clientId, String cycle,
                              BigDecimal rating, BigDecimal peerScore, BigDecimal managerScore, BigDecimal clientNps,
                              BigDecimal selfScore, String calibrationBand, boolean pipRequired,
                              LocalDate reviewPeriodStart, LocalDate reviewPeriodEnd, String comments) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.associateId = associateId;
        this.clientId = clientId;
        this.cycle = cycle;
        this.status = ReviewStatus.IN_PROGRESS;
        this.rating = rating;
        this.peerScore = peerScore;
        this.managerScore = managerScore;
        this.clientNps = clientNps;
        this.selfScore = selfScore;
        this.calibrationBand = calibrationBand;
        this.pipRequired = pipRequired;
        this.reviewPeriodStart = reviewPeriodStart;
        this.reviewPeriodEnd = reviewPeriodEnd;
        this.comments = comments;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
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

    public String getCycle() {
        return cycle;
    }

    public ReviewStatus getStatus() {
        return status;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public BigDecimal getPeerScore() {
        return peerScore;
    }

    public BigDecimal getManagerScore() {
        return managerScore;
    }

    public BigDecimal getClientNps() {
        return clientNps;
    }

    public BigDecimal getSelfScore() {
        return selfScore;
    }

    public String getCalibrationBand() {
        return calibrationBand;
    }

    public boolean isPipRequired() {
        return pipRequired;
    }

    public LocalDate getReviewPeriodStart() {
        return reviewPeriodStart;
    }

    public LocalDate getReviewPeriodEnd() {
        return reviewPeriodEnd;
    }

    public Instant getManagerSignOffAt() {
        return managerSignOffAt;
    }

    public Instant getClientSignOffAt() {
        return clientSignOffAt;
    }

    public UUID getSignedOffById() {
        return signedOffById;
    }

    public String getComments() {
        return comments;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
