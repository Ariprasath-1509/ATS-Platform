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
@Table(name = "htd_interview_schedules")
public class HtdInterviewSchedule {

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

    @Column(name = "scheduled_at", nullable = false)
    private Instant scheduledAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InterviewScheduleStatus status = InterviewScheduleStatus.SCHEDULED;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected HtdInterviewSchedule() {
    }

    public HtdInterviewSchedule(UUID organizationId, UUID profileShareId, UUID clientId, Instant scheduledAt) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.profileShareId = profileShareId;
        this.clientId = clientId;
        this.scheduledAt = scheduledAt;
        this.status = InterviewScheduleStatus.SCHEDULED;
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

    public Instant getScheduledAt() {
        return scheduledAt;
    }

    public InterviewScheduleStatus getStatus() {
        return status;
    }

    public void setStatus(InterviewScheduleStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
