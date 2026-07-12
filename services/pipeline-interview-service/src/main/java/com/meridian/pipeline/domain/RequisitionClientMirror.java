package com.meridian.pipeline.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/** Local mirror of client-demand-service's Requisition.clientId, populated from the requisition-created Kafka topic. */
@Entity
@Table(name = "requisition_client_mirror")
public class RequisitionClientMirror {

    @Id
    @Column(name = "requisition_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID requisitionId;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "client_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID clientId;

    protected RequisitionClientMirror() {
    }

    public RequisitionClientMirror(UUID requisitionId, UUID organizationId, UUID clientId) {
        this.requisitionId = requisitionId;
        this.organizationId = organizationId;
        this.clientId = clientId;
    }

    public UUID getRequisitionId() {
        return requisitionId;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getClientId() {
        return clientId;
    }
}
