package com.meridian.htd.service;

import com.meridian.htd.domain.HtdBatch;
import com.meridian.htd.domain.HtdBatchStatus;
import com.meridian.htd.repository.HtdBatchRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class BatchService {

    private final HtdBatchRepository batchRepository;
    private final TenantContext tenantContext;

    public BatchService(HtdBatchRepository batchRepository, TenantContext tenantContext) {
        this.batchRepository = batchRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public HtdBatch createBatch(UUID organizationId, String batchCode, UUID rcManagerId, UUID mentorId, LocalDate startDate) {
        tenantContext.applyCurrentOrg(organizationId);
        return batchRepository.save(new HtdBatch(organizationId, batchCode, rcManagerId, mentorId, startDate));
    }

    @Transactional
    public HtdBatch updateStatus(UUID organizationId, UUID batchId, HtdBatchStatus status) {
        tenantContext.applyCurrentOrg(organizationId);
        HtdBatch batch = getOrThrow(batchId);
        batch.setStatus(status);
        return batch;
    }

    @Transactional(readOnly = true)
    public List<HtdBatch> listBatches(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return batchRepository.findAll();
    }

    @Transactional(readOnly = true)
    public HtdBatch getBatch(UUID organizationId, UUID batchId) {
        tenantContext.applyCurrentOrg(organizationId);
        return getOrThrow(batchId);
    }

    private HtdBatch getOrThrow(UUID batchId) {
        return batchRepository.findById(batchId).orElseThrow(() -> new NoSuchElementException("Batch not found: " + batchId));
    }
}
