package com.meridian.htd.service;

import com.meridian.htd.domain.HtdScrumTeam;
import com.meridian.htd.repository.HtdScrumTeamRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ScrumTeamService {

    private final HtdScrumTeamRepository scrumTeamRepository;
    private final TenantContext tenantContext;

    public ScrumTeamService(HtdScrumTeamRepository scrumTeamRepository, TenantContext tenantContext) {
        this.scrumTeamRepository = scrumTeamRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public HtdScrumTeam createTeam(UUID organizationId, UUID batchId, String name) {
        tenantContext.applyCurrentOrg(organizationId);
        return scrumTeamRepository.save(new HtdScrumTeam(organizationId, batchId, name));
    }

    @Transactional(readOnly = true)
    public List<HtdScrumTeam> listByBatch(UUID organizationId, UUID batchId) {
        tenantContext.applyCurrentOrg(organizationId);
        return scrumTeamRepository.findByBatchId(batchId);
    }
}
