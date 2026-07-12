package com.meridian.analytics.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

/** Local mirror of a resume-screening result, populated from the {@code application-screened} Kafka topic. */
@Entity
@Table(name = "screening_records")
public class ScreeningRecord {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "application_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID applicationId;

    @Column(name = "match_score", nullable = false)
    private int matchScore;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected ScreeningRecord() {
    }

    public ScreeningRecord(UUID organizationId, UUID applicationId, int matchScore, Instant occurredAt) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.applicationId = applicationId;
        this.matchScore = matchScore;
        this.occurredAt = occurredAt;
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

    public int getMatchScore() {
        return matchScore;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
