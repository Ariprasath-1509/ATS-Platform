package com.meridian.analytics.service;

import com.meridian.analytics.repository.EventCountRepository;
import com.meridian.analytics.repository.EventTypeTotal;
import com.meridian.analytics.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
public class EventCountService {

    private final EventCountRepository eventCountRepository;
    private final TenantContext tenantContext;

    public EventCountService(EventCountRepository eventCountRepository, TenantContext tenantContext) {
        this.eventCountRepository = eventCountRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public void increment(UUID organizationId, String eventType, Instant occurredAt) {
        tenantContext.applyCurrentOrg(organizationId);
        LocalDate occurredDate = occurredAt.atZone(ZoneOffset.UTC).toLocalDate();
        eventCountRepository.increment(organizationId, eventType, occurredDate);
    }

    @Transactional(readOnly = true)
    public List<EventTypeTotal> summarize(UUID organizationId, LocalDate from, LocalDate to) {
        tenantContext.applyCurrentOrg(organizationId);
        return eventCountRepository.summarize(organizationId, from, to);
    }
}
