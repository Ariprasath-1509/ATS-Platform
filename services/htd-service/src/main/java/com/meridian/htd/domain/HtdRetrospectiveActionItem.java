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
@Table(name = "htd_retrospective_action_items")
public class HtdRetrospectiveActionItem {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "retrospective_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID retrospectiveId;

    @Column(nullable = false)
    private String description;

    @Column(name = "owner_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID ownerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActionItemStatus status = ActionItemStatus.OPEN;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected HtdRetrospectiveActionItem() {
    }

    public HtdRetrospectiveActionItem(UUID organizationId, UUID retrospectiveId, String description, UUID ownerId, LocalDate dueDate) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.retrospectiveId = retrospectiveId;
        this.description = description;
        this.ownerId = ownerId;
        this.dueDate = dueDate;
        this.status = ActionItemStatus.OPEN;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getRetrospectiveId() {
        return retrospectiveId;
    }

    public String getDescription() {
        return description;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public ActionItemStatus getStatus() {
        return status;
    }

    public void setStatus(ActionItemStatus status) {
        this.status = status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
