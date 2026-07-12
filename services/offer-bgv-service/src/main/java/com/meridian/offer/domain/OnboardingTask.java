package com.meridian.offer.domain;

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
@Table(name = "onboarding_tasks")
public class OnboardingTask {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "offer_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID offerId;

    @Column(name = "task_type", nullable = false)
    private String taskType;

    @Column(name = "owner_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID ownerId;

    @Column(name = "approver_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID approverId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OnboardingTaskStatus status = OnboardingTaskStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected OnboardingTask() {
    }

    public OnboardingTask(UUID organizationId, UUID offerId, String taskType, UUID ownerId, UUID approverId) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.offerId = offerId;
        this.taskType = taskType;
        this.ownerId = ownerId;
        this.approverId = approverId;
        this.status = OnboardingTaskStatus.PENDING;
        this.createdAt = Instant.now();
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

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(UUID ownerId) {
        this.ownerId = ownerId;
    }

    public UUID getApproverId() {
        return approverId;
    }

    public void setApproverId(UUID approverId) {
        this.approverId = approverId;
    }

    public OnboardingTaskStatus getStatus() {
        return status;
    }

    public void setStatus(OnboardingTaskStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
