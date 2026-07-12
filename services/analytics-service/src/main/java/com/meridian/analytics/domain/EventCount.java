package com.meridian.analytics.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.UUID;

/**
 * One row per (org, event type, day). Rows are never touched via JPA save —
 * see {@link com.meridian.analytics.repository.EventCountRepository#increment}
 * for the upsert path that actually mutates {@code count}. This entity exists
 * for the read side (summary/funnel queries) only.
 */
@Entity
@Table(name = "event_counts")
public class EventCount {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "occurred_date", nullable = false)
    private LocalDate occurredDate;

    @Column(nullable = false)
    private long count;

    protected EventCount() {
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public String getEventType() {
        return eventType;
    }

    public LocalDate getOccurredDate() {
        return occurredDate;
    }

    public long getCount() {
        return count;
    }
}
