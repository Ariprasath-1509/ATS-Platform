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
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "htd_training_records")
public class HtdTrainingRecord {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "batch_resource_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID batchResourceId;

    @Column(name = "training_date", nullable = false)
    private LocalDate trainingDate;

    private String topic;

    @Enumerated(EnumType.STRING)
    @Column(name = "attendance_status", nullable = false)
    private AttendanceStatus attendanceStatus = AttendanceStatus.PRESENT;

    private BigDecimal score;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected HtdTrainingRecord() {
    }

    public HtdTrainingRecord(UUID organizationId, UUID batchResourceId, LocalDate trainingDate, String topic,
                              AttendanceStatus attendanceStatus, BigDecimal score) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.batchResourceId = batchResourceId;
        this.trainingDate = trainingDate;
        this.topic = topic;
        this.attendanceStatus = attendanceStatus != null ? attendanceStatus : AttendanceStatus.PRESENT;
        this.score = score;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getBatchResourceId() {
        return batchResourceId;
    }

    public LocalDate getTrainingDate() {
        return trainingDate;
    }

    public String getTopic() {
        return topic;
    }

    public AttendanceStatus getAttendanceStatus() {
        return attendanceStatus;
    }

    public BigDecimal getScore() {
        return score;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
