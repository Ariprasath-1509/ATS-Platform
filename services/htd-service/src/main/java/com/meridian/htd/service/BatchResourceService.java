package com.meridian.htd.service;

import com.meridian.htd.domain.HtdBatch;
import com.meridian.htd.domain.HtdBatchResource;
import com.meridian.htd.domain.HtdResourceStage;
import com.meridian.htd.repository.HtdBatchRepository;
import com.meridian.htd.repository.HtdBatchResourceRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class BatchResourceService {

    /**
     * The pilot's audit found schema enums that constrain legal *values* but
     * never legal *transitions* — anywhere. This ordering is the fix: a
     * resource can only move to the next stage in sequence, or jump straight
     * to EXITED from anywhere (a dropout/washout can happen at any point).
     * No skipping ahead, no moving backward.
     */
    private static final List<HtdResourceStage> SEQUENCE = List.of(
            HtdResourceStage.ONBOARDING, HtdResourceStage.TRAINING, HtdResourceStage.MOCK_EVALUATION,
            HtdResourceStage.RFD, HtdResourceStage.DEPLOYED);

    private final HtdBatchResourceRepository batchResourceRepository;
    private final HtdBatchRepository batchRepository;
    private final TenantContext tenantContext;

    public BatchResourceService(HtdBatchResourceRepository batchResourceRepository, HtdBatchRepository batchRepository,
                                 TenantContext tenantContext) {
        this.batchResourceRepository = batchResourceRepository;
        this.batchRepository = batchRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public HtdBatchResource assignToBatch(UUID organizationId, UUID batchId, UUID candidateId) {
        tenantContext.applyCurrentOrg(organizationId);

        batchResourceRepository.findByBatchIdAndCandidateId(batchId, candidateId).ifPresent(existing -> {
            throw new IllegalArgumentException("Candidate " + candidateId + " is already assigned to batch " + batchId);
        });

        return batchResourceRepository.save(new HtdBatchResource(organizationId, batchId, candidateId));
    }

    @Transactional
    public HtdBatchResource updateStage(UUID organizationId, UUID resourceId, HtdResourceStage newStage) {
        tenantContext.applyCurrentOrg(organizationId);
        HtdBatchResource resource = getOrThrow(resourceId);
        validateTransition(resource.getStage(), newStage);
        resource.setStage(newStage);
        return resource;
    }

    @Transactional
    public HtdBatchResource assignScrumTeam(UUID organizationId, UUID resourceId, UUID scrumTeamId) {
        tenantContext.applyCurrentOrg(organizationId);
        HtdBatchResource resource = getOrThrow(resourceId);
        resource.setScrumTeamId(scrumTeamId);
        return resource;
    }

    @Transactional(readOnly = true)
    public List<HtdBatchResource> listByBatch(UUID organizationId, UUID batchId) {
        tenantContext.applyCurrentOrg(organizationId);
        return batchResourceRepository.findByBatchId(batchId);
    }

    @Transactional(readOnly = true)
    public HtdBatchResource getResource(UUID organizationId, UUID resourceId) {
        tenantContext.applyCurrentOrg(organizationId);
        return getOrThrow(resourceId);
    }

    /** batchResourceId -> batchId -> HtdBatch.rcManagerId, for services (e.g. deployment notifications) that need to know who owns the batch. */
    @Transactional(readOnly = true)
    public UUID getBatchRcManagerId(UUID organizationId, UUID resourceId) {
        tenantContext.applyCurrentOrg(organizationId);
        HtdBatchResource resource = getOrThrow(resourceId);
        HtdBatch batch = batchRepository.findById(resource.getBatchId())
                .orElseThrow(() -> new NoSuchElementException("Batch not found: " + resource.getBatchId()));
        return batch.getRcManagerId();
    }

    private void validateTransition(HtdResourceStage from, HtdResourceStage to) {
        if (from == HtdResourceStage.EXITED) {
            throw new IllegalArgumentException("Resource has already exited the program; no further transitions are allowed");
        }
        if (to == HtdResourceStage.EXITED) {
            return;
        }
        int fromIndex = SEQUENCE.indexOf(from);
        int toIndex = SEQUENCE.indexOf(to);
        boolean isNextStage = fromIndex >= 0 && fromIndex < SEQUENCE.size() - 1 && toIndex == fromIndex + 1;
        if (!isNextStage) {
            String expected = fromIndex < SEQUENCE.size() - 1 ? SEQUENCE.get(fromIndex + 1).toString() : "EXITED only";
            throw new IllegalArgumentException(
                    "Cannot move from " + from + " to " + to + " — stages advance one at a time (expected: " + expected + ")");
        }
    }

    private HtdBatchResource getOrThrow(UUID resourceId) {
        return batchResourceRepository.findById(resourceId)
                .orElseThrow(() -> new NoSuchElementException("Batch resource not found: " + resourceId));
    }
}
