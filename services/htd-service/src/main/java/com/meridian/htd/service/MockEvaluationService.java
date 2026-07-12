package com.meridian.htd.service;

import com.meridian.htd.domain.HtdMockEvaluation;
import com.meridian.htd.repository.HtdMockEvaluationRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class MockEvaluationService {

    private final HtdMockEvaluationRepository mockEvaluationRepository;
    private final TenantContext tenantContext;

    public MockEvaluationService(HtdMockEvaluationRepository mockEvaluationRepository, TenantContext tenantContext) {
        this.mockEvaluationRepository = mockEvaluationRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public HtdMockEvaluation recordEvaluation(UUID organizationId, UUID batchResourceId, Integer mockNumber,
                                               UUID evaluatorId, BigDecimal score, String feedback) {
        tenantContext.applyCurrentOrg(organizationId);

        boolean duplicateMockNumber = mockEvaluationRepository.findByBatchResourceId(batchResourceId).stream()
                .anyMatch(existing -> existing.getMockNumber().equals(mockNumber));
        if (duplicateMockNumber) {
            throw new IllegalArgumentException("Mock " + mockNumber + " already recorded for this batch resource");
        }

        return mockEvaluationRepository.save(
                new HtdMockEvaluation(organizationId, batchResourceId, mockNumber, evaluatorId, score, feedback));
    }

    @Transactional(readOnly = true)
    public List<HtdMockEvaluation> listByBatchResource(UUID organizationId, UUID batchResourceId) {
        tenantContext.applyCurrentOrg(organizationId);
        return mockEvaluationRepository.findByBatchResourceId(batchResourceId);
    }
}
