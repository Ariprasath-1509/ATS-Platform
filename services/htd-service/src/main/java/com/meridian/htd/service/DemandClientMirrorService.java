package com.meridian.htd.service;

import com.meridian.htd.domain.DemandClientMirror;
import com.meridian.htd.repository.DemandClientMirrorRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class DemandClientMirrorService {

    private final DemandClientMirrorRepository demandClientMirrorRepository;
    private final TenantContext tenantContext;

    public DemandClientMirrorService(DemandClientMirrorRepository demandClientMirrorRepository, TenantContext tenantContext) {
        this.demandClientMirrorRepository = demandClientMirrorRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public void record(UUID organizationId, UUID demandId, UUID clientId) {
        tenantContext.applyCurrentOrg(organizationId);
        if (demandClientMirrorRepository.findById(demandId).isPresent()) {
            return;
        }
        demandClientMirrorRepository.save(new DemandClientMirror(demandId, organizationId, clientId));
    }

    /** Used by ProfileShareService.shareProfile -- absent means the mirror hasn't caught up yet, or predates this feature. */
    @Transactional(readOnly = true)
    public Optional<UUID> resolveClientId(UUID organizationId, UUID demandId) {
        tenantContext.applyCurrentOrg(organizationId);
        return demandClientMirrorRepository.findById(demandId).map(DemandClientMirror::getClientId);
    }
}
