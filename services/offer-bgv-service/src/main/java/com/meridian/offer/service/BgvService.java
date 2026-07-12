package com.meridian.offer.service;

import com.meridian.offer.domain.BgvCase;
import com.meridian.offer.domain.BgvCaseStatus;
import com.meridian.offer.domain.BgvCheck;
import com.meridian.offer.domain.BgvCheckStatus;
import com.meridian.offer.domain.BgvCheckType;
import com.meridian.offer.repository.BgvCaseRepository;
import com.meridian.offer.repository.BgvCheckRepository;
import com.meridian.offer.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class BgvService {

    private final BgvCaseRepository bgvCaseRepository;
    private final BgvCheckRepository bgvCheckRepository;
    private final TenantContext tenantContext;

    public BgvService(BgvCaseRepository bgvCaseRepository, BgvCheckRepository bgvCheckRepository, TenantContext tenantContext) {
        this.bgvCaseRepository = bgvCaseRepository;
        this.bgvCheckRepository = bgvCheckRepository;
        this.tenantContext = tenantContext;
    }

    /** Seeds all 8 checks in PENDING at once — called from OfferService.accept, not exposed as its own endpoint. */
    @Transactional
    public BgvCase createCaseWithChecks(UUID organizationId, UUID offerId, String vendor) {
        tenantContext.applyCurrentOrg(organizationId);

        BgvCase bgvCase = bgvCaseRepository.save(new BgvCase(organizationId, offerId, vendor));
        for (BgvCheckType type : BgvCheckType.values()) {
            bgvCheckRepository.save(new BgvCheck(organizationId, bgvCase.getId(), type));
        }
        return bgvCase;
    }

    /**
     * Updates one check, then re-derives the case's own status from all 8 —
     * FLAGGED if any single check is flagged, COMPLETED only once every check
     * is CLEAR, otherwise IN_PROGRESS. The case never has its status set
     * directly by a caller; it's always computed from its checks.
     */
    @Transactional
    public BgvCheck updateCheckStatus(UUID organizationId, UUID checkId, BgvCheckStatus newStatus) {
        tenantContext.applyCurrentOrg(organizationId);

        BgvCheck check = bgvCheckRepository.findById(checkId)
                .orElseThrow(() -> new NoSuchElementException("BGV check not found: " + checkId));
        check.setStatus(newStatus);

        List<BgvCheck> allChecks = bgvCheckRepository.findByBgvCaseId(check.getBgvCaseId());
        BgvCase bgvCase = bgvCaseRepository.findById(check.getBgvCaseId())
                .orElseThrow(() -> new NoSuchElementException("BGV case not found: " + check.getBgvCaseId()));
        bgvCase.setStatus(deriveCaseStatus(allChecks));

        return check;
    }

    @Transactional(readOnly = true)
    public BgvCase getCase(UUID organizationId, UUID caseId) {
        tenantContext.applyCurrentOrg(organizationId);
        return bgvCaseRepository.findById(caseId).orElseThrow(() -> new NoSuchElementException("BGV case not found: " + caseId));
    }

    /** The only way a client can discover a case's id — nothing else surfaces it (not even OfferResponse). */
    @Transactional(readOnly = true)
    public BgvCase getCaseByOfferId(UUID organizationId, UUID offerId) {
        tenantContext.applyCurrentOrg(organizationId);
        return bgvCaseRepository.findByOfferId(offerId)
                .orElseThrow(() -> new NoSuchElementException("No BGV case for offer: " + offerId));
    }

    @Transactional(readOnly = true)
    public List<BgvCheck> getChecks(UUID organizationId, UUID caseId) {
        tenantContext.applyCurrentOrg(organizationId);
        return bgvCheckRepository.findByBgvCaseId(caseId);
    }

    private BgvCaseStatus deriveCaseStatus(List<BgvCheck> checks) {
        boolean anyFlagged = checks.stream().anyMatch(c -> c.getStatus() == BgvCheckStatus.FLAGGED);
        if (anyFlagged) {
            return BgvCaseStatus.FLAGGED;
        }
        boolean allClear = checks.stream().allMatch(c -> c.getStatus() == BgvCheckStatus.CLEAR);
        if (allClear) {
            return BgvCaseStatus.COMPLETED;
        }
        boolean anyStarted = checks.stream().anyMatch(c -> c.getStatus() != BgvCheckStatus.PENDING);
        return anyStarted ? BgvCaseStatus.IN_PROGRESS : BgvCaseStatus.INITIATED;
    }
}
