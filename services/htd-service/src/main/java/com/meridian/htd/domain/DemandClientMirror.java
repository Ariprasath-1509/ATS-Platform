package com.meridian.htd.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/** Local mirror of client-demand-service's ClientDemand.clientId, populated from the demand-raised Kafka topic. */
@Entity
@Table(name = "demand_client_mirror")
public class DemandClientMirror {

    @Id
    @Column(name = "demand_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID demandId;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "client_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID clientId;

    protected DemandClientMirror() {
    }

    public DemandClientMirror(UUID demandId, UUID organizationId, UUID clientId) {
        this.demandId = demandId;
        this.organizationId = organizationId;
        this.clientId = clientId;
    }

    public UUID getDemandId() {
        return demandId;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getClientId() {
        return clientId;
    }
}
