package com.meridian.notification.security;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Sets the two Postgres session variables the notifications table's RLS
 * policy checks together. Both must be called at the top of a
 * {@code @Transactional} method, before any other query on the same
 * connection. Uses {@code set_config(..., is_local=>true)} so both values
 * are scoped to the current transaction only and can't leak across a pooled
 * connection reused by a different request afterwards.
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

    /** The second RLS dimension notifications add on top of every prior service's org-only isolation — see V1__init.sql. */
    public void applyCurrentUser(UUID userId) {
        entityManager.createNativeQuery("SELECT set_config('app.current_user', :usr, true)")
                .setParameter("usr", userId.toString())
                .getSingleResult();
    }
}
