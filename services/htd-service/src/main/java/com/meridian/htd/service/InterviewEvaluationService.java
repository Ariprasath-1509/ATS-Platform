package com.meridian.htd.service;

import com.meridian.htd.domain.HtdInterviewEvaluation;
import com.meridian.htd.domain.InterviewRecommendation;
import com.meridian.htd.repository.HtdInterviewEvaluationRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class InterviewEvaluationService {

    private final HtdInterviewEvaluationRepository interviewEvaluationRepository;
    private final TenantContext tenantContext;

    public InterviewEvaluationService(HtdInterviewEvaluationRepository interviewEvaluationRepository, TenantContext tenantContext) {
        this.interviewEvaluationRepository = interviewEvaluationRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public HtdInterviewEvaluation recordEvaluation(UUID organizationId, UUID batchResourceId, Integer round,
                                                    UUID evaluatorId, BigDecimal score, String feedback,
                                                    InterviewRecommendation recommendation) {
        tenantContext.applyCurrentOrg(organizationId);

        boolean duplicateRound = interviewEvaluationRepository.findByBatchResourceId(batchResourceId).stream()
                .anyMatch(existing -> existing.getRound().equals(round));
        if (duplicateRound) {
            throw new IllegalArgumentException("Round " + round + " already evaluated for this batch resource");
        }

        return interviewEvaluationRepository.save(
                new HtdInterviewEvaluation(organizationId, batchResourceId, round, evaluatorId, score, feedback, recommendation));
    }

    @Transactional(readOnly = true)
    public List<HtdInterviewEvaluation> listByBatchResource(UUID organizationId, UUID batchResourceId) {
        tenantContext.applyCurrentOrg(organizationId);
        return interviewEvaluationRepository.findByBatchResourceId(batchResourceId);
    }
}
