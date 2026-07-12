package com.meridian.htd.service;

import com.meridian.htd.domain.HtdResumeMilestone;
import com.meridian.htd.repository.HtdResumeMilestoneRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class ResumeMilestoneService {

    private final HtdResumeMilestoneRepository resumeMilestoneRepository;
    private final TenantContext tenantContext;

    public ResumeMilestoneService(HtdResumeMilestoneRepository resumeMilestoneRepository, TenantContext tenantContext) {
        this.resumeMilestoneRepository = resumeMilestoneRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public HtdResumeMilestone createMilestone(UUID organizationId, UUID batchResourceId, String notes) {
        tenantContext.applyCurrentOrg(organizationId);

        resumeMilestoneRepository.findByBatchResourceId(batchResourceId).ifPresent(existing -> {
            throw new IllegalArgumentException("Resume milestone already exists for batch resource " + batchResourceId);
        });

        return resumeMilestoneRepository.save(new HtdResumeMilestone(organizationId, batchResourceId, notes));
    }

    @Transactional
    public HtdResumeMilestone markFinalized(UUID organizationId, UUID milestoneId) {
        tenantContext.applyCurrentOrg(organizationId);
        HtdResumeMilestone milestone = resumeMilestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new NoSuchElementException("Resume milestone not found: " + milestoneId));
        milestone.markFinalized();
        return milestone;
    }

    @Transactional(readOnly = true)
    public HtdResumeMilestone getByBatchResource(UUID organizationId, UUID batchResourceId) {
        tenantContext.applyCurrentOrg(organizationId);
        return resumeMilestoneRepository.findByBatchResourceId(batchResourceId)
                .orElseThrow(() -> new NoSuchElementException("No resume milestone for batch resource " + batchResourceId));
    }
}
