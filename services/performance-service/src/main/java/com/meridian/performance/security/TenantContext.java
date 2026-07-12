package com.meridian.performance.security;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TenantContext {

    @PersistenceContext
    private EntityManager entityManager;

    public void applyCurrentOrg(UUID organizationId) {
        entityManager.createNativeQuery("SELECT set_config('app.current_org', :org, true)")
                .setParameter("org", organizationId.toString())
                .getSingleResult();
    }
}
