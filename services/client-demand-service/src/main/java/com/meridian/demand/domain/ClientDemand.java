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
@Table(name = "client_demands")
public class ClientDemand {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "demand_code", nullable = false)
    private String demandCode;

    @Column(name = "client_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID clientId;

    @Column(name = "project_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID projectId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DemandStatus status = DemandStatus.RAISED;

    @Enumerated(EnumType.STRING)
    @Column(name = "ats_stage", nullable = false)
    private AtsStage atsStage = AtsStage.CLIENT_DEMAND;

    @Column(name = "assigned_rc_manager_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID assignedRcManagerId;

    @Column(name = "assigned_rc_lead_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID assignedRcLeadId;

    @Column(name = "raised_by_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID raisedById;

    @Column(name = "requirement_poc_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID requirementPocId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ClientDemand() {
    }

    public ClientDemand(UUID organizationId, String demandCode, UUID clientId, UUID projectId, UUID raisedById) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.demandCode = demandCode;
        this.clientId = clientId;
        this.projectId = projectId;
        this.raisedById = raisedById;
        this.status = DemandStatus.RAISED;
        this.atsStage = AtsStage.CLIENT_DEMAND;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public String getDemandCode() {
        return demandCode;
    }

    public UUID getClientId() {
        return clientId;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public DemandStatus getStatus() {
        return status;
    }

    public void setStatus(DemandStatus status) {
        this.status = status;
    }

    public AtsStage getAtsStage() {
        return atsStage;
    }

    public void setAtsStage(AtsStage atsStage) {
        this.atsStage = atsStage;
    }

    public UUID getAssignedRcManagerId() {
        return assignedRcManagerId;
    }

    public void setAssignedRcManagerId(UUID assignedRcManagerId) {
        this.assignedRcManagerId = assignedRcManagerId;
    }

    public UUID getAssignedRcLeadId() {
        return assignedRcLeadId;
    }

    public void setAssignedRcLeadId(UUID assignedRcLeadId) {
        this.assignedRcLeadId = assignedRcLeadId;
    }

    public UUID getRaisedById() {
        return raisedById;
    }

    public UUID getRequirementPocId() {
        return requirementPocId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
