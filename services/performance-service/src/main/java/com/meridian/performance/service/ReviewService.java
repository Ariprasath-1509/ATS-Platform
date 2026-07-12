package com.meridian.performance.service;

import com.meridian.performance.domain.PerformanceReview;
import com.meridian.performance.repository.PerformanceReviewRepository;
import com.meridian.performance.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ReviewService {

    private final PerformanceReviewRepository performanceReviewRepository;
    private final TenantContext tenantContext;

    public ReviewService(PerformanceReviewRepository performanceReviewRepository, TenantContext tenantContext) {
        this.performanceReviewRepository = performanceReviewRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public PerformanceReview createReview(UUID organizationId, UUID associateId, UUID clientId, String cycle,
                                           BigDecimal rating, BigDecimal peerScore, BigDecimal managerScore, BigDecimal clientNps,
                                           BigDecimal selfScore, String calibrationBand, boolean pipRequired,
                                           LocalDate reviewPeriodStart, LocalDate reviewPeriodEnd, String comments) {
        tenantContext.applyCurrentOrg(organizationId);
        return performanceReviewRepository.save(new PerformanceReview(organizationId, associateId, clientId, cycle,
                rating, peerScore, managerScore, clientNps, selfScore, calibrationBand, pipRequired,
                reviewPeriodStart, reviewPeriodEnd, comments));
    }

    @Transactional(readOnly = true)
    public List<PerformanceReview> listReviews(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return performanceReviewRepository.findAll();
    }
}
