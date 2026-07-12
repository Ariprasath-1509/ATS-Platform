package com.meridian.htd.service;

import com.meridian.htd.domain.HtdInterviewSchedule;
import com.meridian.htd.repository.HtdInterviewScheduleRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class InterviewScheduleService {

    private final HtdInterviewScheduleRepository interviewScheduleRepository;
    private final TenantContext tenantContext;

    public InterviewScheduleService(HtdInterviewScheduleRepository interviewScheduleRepository, TenantContext tenantContext) {
        this.interviewScheduleRepository = interviewScheduleRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public HtdInterviewSchedule schedule(UUID organizationId, UUID profileShareId, UUID clientId, Instant scheduledAt) {
        tenantContext.applyCurrentOrg(organizationId);
        return interviewScheduleRepository.save(new HtdInterviewSchedule(organizationId, profileShareId, clientId, scheduledAt));
    }

    @Transactional(readOnly = true)
    public List<HtdInterviewSchedule> listByProfileShare(UUID organizationId, UUID profileShareId) {
        tenantContext.applyCurrentOrg(organizationId);
        return interviewScheduleRepository.findByProfileShareId(profileShareId);
    }
}
