package com.meridian.performance.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "recognitions")
public class Recognition {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "giver_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID giverId;

    @Column(name = "receiver_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID receiverId;

    @Column(name = "associate_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID associateId;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    private int points;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Recognition() {
    }

    public Recognition(UUID organizationId, UUID giverId, UUID receiverId, UUID associateId, String message, Integer points) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.giverId = giverId;
        this.receiverId = receiverId;
        this.associateId = associateId;
        this.message = message;
        this.points = points != null ? points : 10;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getGiverId() {
        return giverId;
    }

    public UUID getReceiverId() {
        return receiverId;
    }

    public UUID getAssociateId() {
        return associateId;
    }

    public String getMessage() {
        return message;
    }

    public int getPoints() {
        return points;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
