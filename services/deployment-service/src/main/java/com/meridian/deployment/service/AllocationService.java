package com.meridian.deployment.service;

import com.meridian.deployment.domain.ProjectAllocation;
import com.meridian.deployment.repository.ProjectAllocationRepository;
import com.meridian.deployment.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class AllocationService {

    private final ProjectAllocationRepository projectAllocationRepository;
    private final AssociateService associateService;
    private final TenantContext tenantContext;

    public AllocationService(ProjectAllocationRepository projectAllocationRepository, AssociateService associateService,
                              TenantContext tenantContext) {
        this.projectAllocationRepository = projectAllocationRepository;
        this.associateService = associateService;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public ProjectAllocation createAllocation(UUID organizationId, UUID associateId, UUID projectId, BigDecimal allocationPercent,
                                               boolean billable, BigDecimal billingRate, BigDecimal costRate,
                                               BigDecimal utilizationTarget, UUID approvedById, String notes) {
        tenantContext.applyCurrentOrg(organizationId);
        var allocation = projectAllocationRepository.save(new ProjectAllocation(
                organizationId, associateId, projectId, allocationPercent, billable, billingRate, costRate,
                utilizationTarget, approvedById, notes));
        // Mirrors ats-portal's /api/allocations: creating an allocation auto-approves
        // itself (see the entity constructor) and immediately flips the associate off
        // the bench — no separate "approve" or "deploy" step.
        associateService.markDeployed(organizationId, associateId);
        return allocation;
    }

    @Transactional
    public ProjectAllocation updateAllocation(UUID organizationId, UUID id, BigDecimal allocationPercent,
                                               LocalDate endDate, Boolean billable, String notes) {
        tenantContext.applyCurrentOrg(organizationId);
        ProjectAllocation allocation = projectAllocationRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Allocation not found: " + id));
        if (allocationPercent != null) {
            allocation.setAllocationPercent(allocationPercent);
        }
        if (endDate != null) {
            allocation.setEndDate(endDate);
        }
        if (billable != null) {
            allocation.setBillable(billable);
        }
        if (notes != null) {
            allocation.setNotes(notes);
        }
        return allocation;
    }

    @Transactional(readOnly = true)
    public List<ProjectAllocation> listAllocations(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return projectAllocationRepository.findAll();
    }
}
