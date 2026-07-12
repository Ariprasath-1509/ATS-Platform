package com.meridian.identity.domain;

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

/**
 * Local mirror of a Keycloak identity, scoped to one organization.
 * Keycloak owns authentication; this table owns org-membership and role —
 * the thing the {@code tenant_isolation_app_users} RLS policy actually protects.
 */
@Entity
@Table(name = "app_users")
public class AppUser {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID organizationId;

    @Column(name = "keycloak_id", nullable = false, unique = true)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID keycloakId;

    @Column(nullable = false)
    private String email;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AtsRole role;

    @Column(name = "client_id")
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID clientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected AppUser() {
    }

    public AppUser(UUID organizationId, UUID keycloakId, String email, String displayName, AtsRole role, UUID clientId) {
        this.id = UUID.randomUUID();
        this.organizationId = organizationId;
        this.keycloakId = keycloakId;
        this.email = email;
        this.displayName = displayName;
        this.role = role;
        this.clientId = clientId;
        this.status = UserStatus.ACTIVE;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getKeycloakId() {
        return keycloakId;
    }

    public String getEmail() {
        return email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public AtsRole getRole() {
        return role;
    }

    public void setRole(AtsRole role) {
        this.role = role;
    }

    public UUID getClientId() {
        return clientId;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
