package com.meridian.demand.security;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Sets the Postgres session variable every table's RLS policy checks. Must be
 * called at the top of a {@code @Transactional} method, before any other
 * query on the same connection. Uses {@code set_config(..., is_local=>true)}
 * so the value is scoped to the current transaction only and can't leak
 * across a pooled connection reused by a different request afterwards.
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
     * Sets (or clears) the second, finer-grained scoping dimension used by the
     * restrictive per-client RLS policies on {@code clients}/{@code client_demands}/
     * {@code requisitions}. Pass {@code null} for staff callers — an empty
     * session var makes the restrictive policy a no-op (full org visibility).
     */
    public void applyCurrentClient(UUID clientId) {
        entityManager.createNativeQuery("SELECT set_config('app.current_client', :client, true)")
                .setParameter("client", clientId == null ? "" : clientId.toString())
                .getSingleResult();
    }
}
