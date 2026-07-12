package com.meridian.notification.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/** Local mirror of identity-service's (userId, role) pairs, kept in sync via the user-provisioned Kafka stream -- see NotificationEventListener.onUserProvisioned. Consulted only for role-broadcast lookups. */
@Entity
@Table(name = "user_role_mirror")
public class UserRoleMirror {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(nullable = false)
    private String role;

    protected UserRoleMirror() {
    }

    public UserRoleMirror(UUID userId, UUID organizationId, String role) {
        this.userId = userId;
        this.organizationId = organizationId;
        this.role = role;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
