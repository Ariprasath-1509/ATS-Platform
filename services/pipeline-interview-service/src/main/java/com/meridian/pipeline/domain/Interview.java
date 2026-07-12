package com.meridian.pipeline.domain;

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
@Table(name = "interviews")
public class Interview {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "application_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID applicationId;

    @Column(nullable = false)
    private Integer round;

    @Column(name = "panelist_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID panelistId;

    @Column(name = "scheduled_at", nullable = false)
    private Instant scheduledAt;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes = 60;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InterviewStatus status = InterviewStatus.SCHEDULED;

    @Column(name = "scorecard_notes")
    private String scorecardNotes;

    @Column(name = "candidate_nps")
    private Integer candidateNps;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Interview() {
    }

    public Interview(UUID organizationId, UUID applicationId, Integer round, UUID panelistId,
                      Instant scheduledAt, Integer durationMinutes) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.applicationId = applicationId;
        this.round = round;
        this.panelistId = panelistId;
        this.scheduledAt = scheduledAt;
        this.durationMinutes = durationMinutes != null ? durationMinutes : 60;
        this.status = InterviewStatus.SCHEDULED;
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

    public Integer getRound() {
        return round;
    }

    public UUID getPanelistId() {
        return panelistId;
    }

    public void setPanelistId(UUID panelistId) {
        this.panelistId = panelistId;
    }

    public Instant getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(Instant scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public InterviewStatus getStatus() {
        return status;
    }

    public void setStatus(InterviewStatus status) {
        this.status = status;
    }

    public String getScorecardNotes() {
        return scorecardNotes;
    }

    public void setScorecardNotes(String scorecardNotes) {
        this.scorecardNotes = scorecardNotes;
    }

    public Integer getCandidateNps() {
        return candidateNps;
    }

    public void setCandidateNps(Integer candidateNps) {
        this.candidateNps = candidateNps;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
