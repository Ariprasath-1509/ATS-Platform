package com.meridian.htd.service;

import com.meridian.htd.domain.HtdRetrospective;
import com.meridian.htd.repository.HtdRetrospectiveRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class RetrospectiveService {

    private final HtdRetrospectiveRepository retrospectiveRepository;
    private final TenantContext tenantContext;

    public RetrospectiveService(HtdRetrospectiveRepository retrospectiveRepository, TenantContext tenantContext) {
        this.retrospectiveRepository = retrospectiveRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public HtdRetrospective createRetrospective(UUID organizationId, UUID batchId, String monthKey, String summary, UUID createdById) {
        tenantContext.applyCurrentOrg(organizationId);

        retrospectiveRepository.findByBatchIdAndMonthKey(batchId, monthKey).ifPresent(existing -> {
            throw new IllegalArgumentException("A retrospective for batch " + batchId + " and month " + monthKey + " already exists");
        });

        return retrospectiveRepository.save(new HtdRetrospective(organizationId, batchId, monthKey, summary, createdById));
    }

    @Transactional(readOnly = true)
    public List<HtdRetrospective> listByBatch(UUID organizationId, UUID batchId) {
        tenantContext.applyCurrentOrg(organizationId);
        return batchId != null ? retrospectiveRepository.findByBatchId(batchId) : retrospectiveRepository.findAll();
    }

    @Transactional(readOnly = true)
    public HtdRetrospective getById(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        return retrospectiveRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Retrospective not found: " + id));
    }
}
