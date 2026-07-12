package com.meridian.deployment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "project_allocations")
public class ProjectAllocation {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "associate_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID associateId;

    @Column(name = "project_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID projectId;

    @Column(name = "allocation_percent", nullable = false)
    private BigDecimal allocationPercent;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "effective_date")
    private LocalDate effectiveDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(nullable = false)
    private boolean billable;

    @Column(name = "billing_rate")
    private BigDecimal billingRate;

    @Column(name = "cost_rate")
    private BigDecimal costRate;

    @Column(name = "utilization_target")
    private BigDecimal utilizationTarget;

    @Column(name = "client_approved_at")
    private Instant clientApprovedAt;

    @Column(name = "approved_by_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID approvedById;

    @Column
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ProjectAllocation() {
    }

    public ProjectAllocation(UUID organizationId, UUID associateId, UUID projectId, BigDecimal allocationPercent,
                              boolean billable, BigDecimal billingRate, BigDecimal costRate, BigDecimal utilizationTarget,
                              UUID approvedById, String notes) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.associateId = associateId;
        this.projectId = projectId;
        this.allocationPercent = allocationPercent;
        this.startDate = LocalDate.now();
        this.effectiveDate = LocalDate.now();
        this.billable = billable;
        this.billingRate = billingRate;
        this.costRate = costRate;
        this.utilizationTarget = utilizationTarget;
        this.clientApprovedAt = Instant.now();
        this.approvedById = approvedById;
        this.notes = notes;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getAssociateId() {
        return associateId;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public BigDecimal getAllocationPercent() {
        return allocationPercent;
    }

    public void setAllocationPercent(BigDecimal allocationPercent) {
        this.allocationPercent = allocationPercent;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public boolean isBillable() {
        return billable;
    }

    public void setBillable(boolean billable) {
        this.billable = billable;
    }

    public BigDecimal getBillingRate() {
        return billingRate;
    }

    public BigDecimal getCostRate() {
        return costRate;
    }

    public BigDecimal getUtilizationTarget() {
        return utilizationTarget;
    }

    public Instant getClientApprovedAt() {
        return clientApprovedAt;
    }

    public UUID getApprovedById() {
        return approvedById;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
