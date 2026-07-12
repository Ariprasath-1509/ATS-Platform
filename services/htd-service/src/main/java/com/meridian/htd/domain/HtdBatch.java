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
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "htd_batches")
public class HtdBatch {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "batch_code", nullable = false)
    private String batchCode;

    @Column(name = "rc_manager_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID rcManagerId;

    @Column(name = "mentor_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID mentorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HtdBatchStatus status = HtdBatchStatus.FORMING;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected HtdBatch() {
    }

    public HtdBatch(UUID organizationId, String batchCode, UUID rcManagerId, UUID mentorId, LocalDate startDate) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.batchCode = batchCode;
        this.rcManagerId = rcManagerId;
        this.mentorId = mentorId;
        this.startDate = startDate;
        this.status = HtdBatchStatus.FORMING;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public String getBatchCode() {
        return batchCode;
    }

    public UUID getRcManagerId() {
        return rcManagerId;
    }

    public UUID getMentorId() {
        return mentorId;
    }

    public HtdBatchStatus getStatus() {
        return status;
    }

    public void setStatus(HtdBatchStatus status) {
        this.status = status;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
