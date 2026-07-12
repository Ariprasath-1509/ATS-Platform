package com.meridian.pipeline.service;

import com.meridian.pipeline.domain.RequisitionClientMirror;
import com.meridian.pipeline.repository.RequisitionClientMirrorRepository;
import com.meridian.pipeline.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class RequisitionClientMirrorService {

    private final RequisitionClientMirrorRepository requisitionClientMirrorRepository;
    private final TenantContext tenantContext;

    public RequisitionClientMirrorService(RequisitionClientMirrorRepository requisitionClientMirrorRepository, TenantContext tenantContext) {
        this.requisitionClientMirrorRepository = requisitionClientMirrorRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public void record(UUID organizationId, UUID requisitionId, UUID clientId) {
        tenantContext.applyCurrentOrg(organizationId);
        if (requisitionClientMirrorRepository.findById(requisitionId).isPresent()) {
            return;
        }
        requisitionClientMirrorRepository.save(new RequisitionClientMirror(requisitionId, organizationId, clientId));
    }

    /** Used by ApplicationService.shareWithClient -- absent means the mirror hasn't caught up yet, or predates this feature. */
    @Transactional(readOnly = true)
    public Optional<UUID> resolveClientId(UUID organizationId, UUID requisitionId) {
        tenantContext.applyCurrentOrg(organizationId);
        return requisitionClientMirrorRepository.findById(requisitionId).map(RequisitionClientMirror::getClientId);
    }
}
