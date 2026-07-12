package com.meridian.analytics.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Local mirror of an accepted offer's CTC, populated from the (already-existing) {@code offer-accepted} Kafka topic. */
@Entity
@Table(name = "accepted_offer_records")
public class AcceptedOfferRecord {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "offer_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID offerId;

    @Column(name = "ctc_fixed", nullable = false)
    private BigDecimal ctcFixed;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected AcceptedOfferRecord() {
    }

    public AcceptedOfferRecord(UUID organizationId, UUID offerId, BigDecimal ctcFixed, Instant occurredAt) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.offerId = offerId;
        this.ctcFixed = ctcFixed;
        this.occurredAt = occurredAt;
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

    public BigDecimal getCtcFixed() {
        return ctcFixed;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
