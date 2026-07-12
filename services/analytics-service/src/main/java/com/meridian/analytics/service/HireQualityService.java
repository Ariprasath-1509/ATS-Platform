package com.meridian.analytics.service;

import com.meridian.analytics.domain.AcceptedOfferRecord;
import com.meridian.analytics.domain.ScreeningRecord;
import com.meridian.analytics.repository.AcceptedOfferRecordRepository;
import com.meridian.analytics.repository.ScreeningRecordRepository;
import com.meridian.analytics.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class HireQualityService {

    private final ScreeningRecordRepository screeningRecordRepository;
    private final AcceptedOfferRecordRepository acceptedOfferRecordRepository;
    private final TenantContext tenantContext;

    public HireQualityService(ScreeningRecordRepository screeningRecordRepository,
                               AcceptedOfferRecordRepository acceptedOfferRecordRepository,
                               TenantContext tenantContext) {
        this.screeningRecordRepository = screeningRecordRepository;
        this.acceptedOfferRecordRepository = acceptedOfferRecordRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public void recordScreening(UUID organizationId, UUID applicationId, int matchScore, Instant occurredAt) {
        tenantContext.applyCurrentOrg(organizationId);
        if (screeningRecordRepository.findByApplicationId(applicationId).isPresent()) {
            return;
        }
        screeningRecordRepository.save(new ScreeningRecord(organizationId, applicationId, matchScore, occurredAt));
    }

    @Transactional
    public void recordAcceptedOffer(UUID organizationId, UUID offerId, BigDecimal ctcFixed, Instant occurredAt) {
        tenantContext.applyCurrentOrg(organizationId);
        if (acceptedOfferRecordRepository.findByOfferId(offerId).isPresent()) {
            return;
        }
        acceptedOfferRecordRepository.save(new AcceptedOfferRecord(organizationId, offerId, ctcFixed, occurredAt));
    }

    @Transactional(readOnly = true)
    public Map<String, Long> hireQualityForecast(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        List<ScreeningRecord> records = screeningRecordRepository.findByOrganizationId(organizationId);

        Map<String, Long> bands = new LinkedHashMap<>();
        bands.put("High", 0L);
        bands.put("Standard", 0L);
        bands.put("Review", 0L);

        for (ScreeningRecord record : records) {
            String band = record.getMatchScore() >= 75 ? "High" : record.getMatchScore() >= 50 ? "Standard" : "Review";
            bands.merge(band, 1L, Long::sum);
        }
        return bands;
    }

    @Transactional(readOnly = true)
    public CostPerHire costPerHire(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        List<AcceptedOfferRecord> records = acceptedOfferRecordRepository.findByOrganizationId(organizationId);

        if (records.isEmpty()) {
            return new CostPerHire(BigDecimal.ZERO, 0);
        }

        BigDecimal total = records.stream().map(AcceptedOfferRecord::getCtcFixed).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = total.divide(BigDecimal.valueOf(records.size()), 2, RoundingMode.HALF_UP);
        return new CostPerHire(average, records.size());
    }

    public record CostPerHire(BigDecimal averageCtcFixed, int sampleSize) {
    }
}
