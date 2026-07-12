package com.meridian.identity.service;

import com.meridian.identity.domain.Organization;
import com.meridian.identity.domain.OrganizationStatus;
import com.meridian.identity.domain.PlanTier;
import com.meridian.identity.repository.AppUserRepository;
import com.meridian.identity.repository.OrganizationRepository;
import com.meridian.identity.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Organizations are the tenant root — deliberately not RLS-scoped, since a
 * SYS_ADMIN legitimately needs to see across all of them. Authorization here
 * is role-gated at the controller ({@code @PreAuthorize}), not row-filtered.
 */
@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final AppUserRepository appUserRepository;
    private final TenantContext tenantContext;

    public OrganizationService(OrganizationRepository organizationRepository, AppUserRepository appUserRepository,
                                TenantContext tenantContext) {
        this.organizationRepository = organizationRepository;
        this.appUserRepository = appUserRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public Organization createOrganization(String name, String slug, PlanTier planTier) {
        organizationRepository.findBySlug(slug).ifPresent(existing -> {
            throw new IllegalArgumentException("An organization with slug '" + slug + "' already exists");
        });
        return organizationRepository.save(new Organization(name, slug, planTier));
    }

    @Transactional(readOnly = true)
    public List<Organization> listOrganizations() {
        return organizationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Organization getOrganization(UUID id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Organization not found: " + id));
    }

    @Transactional
    public Organization updateOrganization(UUID id, String name, PlanTier planTier, OrganizationStatus status) {
        Organization org = organizationRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Organization not found: " + id));
        if (name != null) {
            org.setName(name);
        }
        if (planTier != null) {
            org.setPlanTier(planTier);
        }
        if (status != null) {
            org.setStatus(status);
        }
        return org;
    }

    /**
     * Hard-deletes only if the org has never had a user provisioned into it —
     * otherwise every other service's foreign keys (createdById, ownerId, etc.)
     * would dangle. Use {@link #updateOrganization} with SUSPENDED instead for
     * an org that already has users.
     */
    @Transactional
    public void deleteOrganization(UUID id) {
        Organization org = organizationRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Organization not found: " + id));
        tenantContext.applyCurrentOrg(id);
        if (appUserRepository.count() > 0) {
            throw new IllegalArgumentException(
                    "Cannot delete organization '" + org.getName() + "' — it still has provisioned users. Suspend it instead.");
        }
        organizationRepository.delete(org);
    }
}
