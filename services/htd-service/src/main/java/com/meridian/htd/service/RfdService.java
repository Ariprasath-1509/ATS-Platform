package com.meridian.htd.service;

import com.meridian.htd.domain.HtdRfdResource;
import com.meridian.htd.domain.HtdResourceStage;
import com.meridian.htd.domain.RfdResourceStatus;
import com.meridian.htd.repository.HtdRfdResourceRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class RfdService {

    private final HtdRfdResourceRepository rfdResourceRepository;
    private final BatchResourceService batchResourceService;
    private final TenantContext tenantContext;

    public RfdService(HtdRfdResourceRepository rfdResourceRepository, BatchResourceService batchResourceService,
                       TenantContext tenantContext) {
        this.rfdResourceRepository = rfdResourceRepository;
        this.batchResourceService = batchResourceService;
        this.tenantContext = tenantContext;
    }

    /**
     * Reuses BatchResourceService's existing forward-only state machine
     * (MOCK_EVALUATION -> RFD is legal, anything else rejected there) and
     * creates the RFD pool entry in the same transaction — mirroring the
     * Phase 1c pattern where accepting an offer creates its BGV case as one
     * atomic step, not a separate manual one.
     */
    @Transactional
    public HtdRfdResource markReadyForDeployment(UUID organizationId, UUID batchResourceId, String skillSummary) {
        tenantContext.applyCurrentOrg(organizationId);

        batchResourceService.updateStage(organizationId, batchResourceId, HtdResourceStage.RFD);

        return rfdResourceRepository.save(new HtdRfdResource(organizationId, batchResourceId, skillSummary));
    }

    @Transactional(readOnly = true)
    public List<HtdRfdResource> listByStatus(UUID organizationId, RfdResourceStatus status) {
        tenantContext.applyCurrentOrg(organizationId);
        return status != null ? rfdResourceRepository.findByStatus(status) : rfdResourceRepository.findAll();
    }

    @Transactional(readOnly = true)
    public HtdRfdResource getById(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        return rfdResourceRepository.findById(id).orElseThrow(() -> new NoSuchElementException("RFD resource not found: " + id));
    }
}
