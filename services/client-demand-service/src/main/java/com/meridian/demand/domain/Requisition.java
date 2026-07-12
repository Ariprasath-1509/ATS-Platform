package com.meridian.demand.domain;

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
@Table(name = "requisitions")
public class Requisition {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "client_demand_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID clientDemandId;

    @Column(name = "client_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID clientId;

    @Column(name = "cost_center_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID costCenterId;

    @Column(name = "role_taxonomy_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID roleTaxonomyId;

    @Column(name = "hiring_manager_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID hiringManagerId;

    @Column(name = "created_by_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID createdById;

    @Column(name = "approval_level", nullable = false)
    private Integer approvalLevel = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequisitionStatus status = RequisitionStatus.DRAFT;

    @Column(name = "jd_text")
    private String jdText;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Requisition() {
    }

    public Requisition(UUID organizationId, UUID clientDemandId, UUID clientId, UUID costCenterId, UUID roleTaxonomyId,
                        UUID hiringManagerId, UUID createdById, String jdText) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.clientDemandId = clientDemandId;
        this.clientId = clientId;
        this.costCenterId = costCenterId;
        this.roleTaxonomyId = roleTaxonomyId;
        this.hiringManagerId = hiringManagerId;
        this.createdById = createdById;
        this.jdText = jdText;
        this.approvalLevel = 0;
        this.status = RequisitionStatus.DRAFT;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getClientDemandId() {
        return clientDemandId;
    }

    public UUID getClientId() {
        return clientId;
    }

    public UUID getCostCenterId() {
        return costCenterId;
    }

    public void setCostCenterId(UUID costCenterId) {
        this.costCenterId = costCenterId;
    }

    public UUID getRoleTaxonomyId() {
        return roleTaxonomyId;
    }

    public void setRoleTaxonomyId(UUID roleTaxonomyId) {
        this.roleTaxonomyId = roleTaxonomyId;
    }

    public UUID getHiringManagerId() {
        return hiringManagerId;
    }

    public void setHiringManagerId(UUID hiringManagerId) {
        this.hiringManagerId = hiringManagerId;
    }

    public UUID getCreatedById() {
        return createdById;
    }

    public Integer getApprovalLevel() {
        return approvalLevel;
    }

    public RequisitionStatus getStatus() {
        return status;
    }

    public void setStatus(RequisitionStatus status) {
        this.status = status;
    }

    public String getJdText() {
        return jdText;
    }

    public void setJdText(String jdText) {
        this.jdText = jdText;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
