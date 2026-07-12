package com.meridian.identity.security;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Sets the Postgres session variable the {@code tenant_isolation_app_users} RLS
 * policy checks. Must be called at the very top of a {@code @Transactional}
 * method, before any other query on the same connection.
 *
 * <p>Uses {@code set_config(..., is_local => true)} rather than session-level
 * {@code SET}, so the value is scoped to the current transaction only and is
 * automatically cleared on commit/rollback — safe to use with a pooled
 * connection that gets reused by a different request afterwards.
 */
@Component
public class TenantContext {

    @PersistenceContext
    private EntityManager entityManager;

    public void applyCurrentOrg(UUID organizationId) {
        entityManager.createNativeQuery("SELECT set_config('app.current_org', :org, true)")
                .setParameter("org", organizationId.toString())
                .getSingleResult();
    }

    /**
     * Bootstrap-only escape hatch for resolving a user's own row before their
     * org is known (see the RLS policy comment in V1__init.sql) — never use
     * this as a substitute for {@link #applyCurrentOrg} on org-scoped queries.
     */
    public void applyCurrentKeycloakId(UUID keycloakId) {
        entityManager.createNativeQuery("SELECT set_config('app.current_keycloak_id', :kcid, true)")
                .setParameter("kcid", keycloakId.toString())
                .getSingleResult();
    }
}
