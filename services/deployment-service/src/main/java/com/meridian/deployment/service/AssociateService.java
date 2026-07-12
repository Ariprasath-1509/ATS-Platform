package com.meridian.deployment.service;

import com.meridian.deployment.domain.Associate;
import com.meridian.deployment.domain.AssociateStatus;
import com.meridian.deployment.repository.AssociateRepository;
import com.meridian.deployment.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * The associate registry is a read-model fed entirely by Kafka — there is no
 * REST create endpoint. See {@link com.meridian.deployment.event.AssociateEventListener}
 * for the two producers this consumes.
 */
@Service
public class AssociateService {

    private final AssociateRepository associateRepository;
    private final TenantContext tenantContext;

    public AssociateService(AssociateRepository associateRepository, TenantContext tenantContext) {
        this.associateRepository = associateRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public void upsertFromOffer(UUID organizationId, UUID candidateId) {
        tenantContext.applyCurrentOrg(organizationId);
        // An offer-accept that arrives for a candidate already tracked (e.g. already
        // deployed via HTD) must not downgrade them back to the bench.
        if (associateRepository.findByCandidateId(candidateId).isPresent()) {
            return;
        }
        associateRepository.save(new Associate(organizationId, candidateId, AssociateStatus.ON_BENCH, Instant.now(), false));
    }

    @Transactional
    public void upsertFromDeployment(UUID organizationId, UUID candidateId) {
        tenantContext.applyCurrentOrg(organizationId);
        var existing = associateRepository.findByCandidateId(candidateId);
        if (existing.isPresent()) {
            Associate associate = existing.get();
            associate.setStatus(AssociateStatus.DEPLOYED);
            associate.setBenchSince(null);
            associate.setBillable(true);
            return;
        }
        associateRepository.save(new Associate(organizationId, candidateId, AssociateStatus.DEPLOYED, null, true));
    }

    @Transactional
    public void markDeployed(UUID organizationId, UUID associateId) {
        tenantContext.applyCurrentOrg(organizationId);
        Associate associate = associateRepository.findById(associateId)
                .orElseThrow(() -> new java.util.NoSuchElementException("Associate not found: " + associateId));
        associate.setStatus(AssociateStatus.DEPLOYED);
        associate.setBenchSince(null);
    }

    @Transactional(readOnly = true)
    public List<Associate> listAssociates(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return associateRepository.findAll();
    }
}
