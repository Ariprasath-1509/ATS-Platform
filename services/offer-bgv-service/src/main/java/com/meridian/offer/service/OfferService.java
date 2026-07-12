package com.meridian.offer.service;

import com.meridian.offer.domain.Offer;
import com.meridian.offer.domain.OfferStatus;
import com.meridian.offer.event.EventPublisher;
import com.meridian.offer.repository.OfferRepository;
import com.meridian.offer.security.TenantContext;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

@Service
public class OfferService {

    /** Anything not in this terminal set counts as "active" for the one-offer-per-candidate check. */
    private static final Set<OfferStatus> TERMINAL_STATUSES = EnumSet.of(OfferStatus.DECLINED, OfferStatus.WITHDRAWN);

    private final OfferRepository offerRepository;
    private final BgvService bgvService;
    private final TenantContext tenantContext;
    private final EventPublisher eventPublisher;

    public OfferService(OfferRepository offerRepository, BgvService bgvService, TenantContext tenantContext,
                         EventPublisher eventPublisher) {
        this.offerRepository = offerRepository;
        this.bgvService = bgvService;
        this.tenantContext = tenantContext;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Offer createOffer(UUID organizationId, UUID applicationId, UUID candidateId, BigDecimal ctcFixed,
                              BigDecimal ctcVariable, BigDecimal bandMin, BigDecimal bandMax, UUID createdById) {
        tenantContext.applyCurrentOrg(organizationId);

        boolean hasActiveOffer = offerRepository.findByCandidateId(candidateId).stream()
                .anyMatch(existing -> !TERMINAL_STATUSES.contains(existing.getStatus()));
        if (hasActiveOffer) {
            throw new IllegalArgumentException("Candidate " + candidateId + " already has an active offer");
        }

        BigDecimal midpoint = bandMin.add(bandMax).divide(BigDecimal.valueOf(2), MathContext.DECIMAL64);
        BigDecimal compaRatio = ctcFixed.divide(midpoint, 4, RoundingMode.HALF_UP);
        boolean bandBreach = ctcFixed.compareTo(bandMin) < 0 || ctcFixed.compareTo(bandMax) > 0;

        return offerRepository.save(new Offer(organizationId, applicationId, candidateId, ctcFixed, ctcVariable,
                bandMin, bandMax, compaRatio, bandBreach, createdById));
    }

    /** Accepting an offer is what triggers background verification — not a separate manual step. */
    @Transactional
    public Offer accept(UUID organizationId, UUID offerId) {
        tenantContext.applyCurrentOrg(organizationId);
        Offer offer = getOrThrow(offerId);
        offer.setStatus(OfferStatus.ACCEPTED);
        bgvService.createCaseWithChecks(organizationId, offerId, null);
        eventPublisher.publishOfferAccepted(organizationId, offer.getCreatedById(), offerId, offer.getCandidateId(), offer.getCtcFixed());
        return offer;
    }

    @Transactional
    public Offer decline(UUID organizationId, UUID offerId) {
        tenantContext.applyCurrentOrg(organizationId);
        Offer offer = getOrThrow(offerId);
        offer.setStatus(OfferStatus.DECLINED);
        return offer;
    }

    @Transactional(readOnly = true)
    public List<Offer> listOffers(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return offerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Offer getOffer(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        return getOrThrow(id);
    }

    /** Mirrors ats-portal's reportOffers -- most-recent-first, capped at 2000 rows. */
    @Transactional(readOnly = true)
    public List<Offer> reportOffers(UUID organizationId, Instant from, Instant to) {
        tenantContext.applyCurrentOrg(organizationId);
        return offerRepository.findForReport(from, to, PageRequest.of(0, 2000));
    }

    /** Guarded to DRAFT -- once an offer has moved into the approval/extend workflow, its economics shouldn't be silently rewritten. */
    @Transactional
    public Offer updateOffer(UUID organizationId, UUID offerId, BigDecimal ctcFixed, BigDecimal ctcVariable,
                              BigDecimal bandMin, BigDecimal bandMax, UUID approverId) {
        tenantContext.applyCurrentOrg(organizationId);
        Offer offer = getOrThrow(offerId);
        if (offer.getStatus() != OfferStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot edit offer terms — only DRAFT offers can be edited (current status: " + offer.getStatus() + ")");
        }

        if (ctcFixed != null) {
            offer.setCtcFixed(ctcFixed);
        }
        if (ctcVariable != null) {
            offer.setCtcVariable(ctcVariable);
        }
        if (bandMin != null) {
            offer.setBandMin(bandMin);
        }
        if (bandMax != null) {
            offer.setBandMax(bandMax);
        }
        if (approverId != null) {
            offer.setApproverId(approverId);
        }

        if (ctcFixed != null || bandMin != null || bandMax != null) {
            BigDecimal midpoint = offer.getBandMin().add(offer.getBandMax()).divide(BigDecimal.valueOf(2), MathContext.DECIMAL64);
            offer.setCompaRatio(offer.getCtcFixed().divide(midpoint, 4, RoundingMode.HALF_UP));
            offer.setBandBreach(offer.getCtcFixed().compareTo(offer.getBandMin()) < 0 || offer.getCtcFixed().compareTo(offer.getBandMax()) > 0);
        }

        return offer;
    }

    @Transactional
    public void deleteOffer(UUID organizationId, UUID offerId) {
        tenantContext.applyCurrentOrg(organizationId);
        Offer offer = getOrThrow(offerId);
        if (offer.getStatus() != OfferStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot delete offer — only DRAFT offers can be deleted (current status: " + offer.getStatus() + ")");
        }
        offerRepository.delete(offer);
    }

    private Offer getOrThrow(UUID offerId) {
        return offerRepository.findById(offerId).orElseThrow(() -> new NoSuchElementException("Offer not found: " + offerId));
    }
}
