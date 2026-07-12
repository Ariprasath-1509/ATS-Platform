package com.meridian.demand.service;

import com.meridian.demand.domain.Requisition;
import com.meridian.demand.domain.RequisitionStatus;
import com.meridian.demand.event.EventPublisher;
import com.meridian.demand.repository.RequisitionRepository;
import com.meridian.demand.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class RequisitionService {

    private final RequisitionRepository requisitionRepository;
    private final ClientDemandService clientDemandService;
    private final TenantContext tenantContext;
    private final EventPublisher eventPublisher;

    public RequisitionService(RequisitionRepository requisitionRepository, ClientDemandService clientDemandService,
                               TenantContext tenantContext, EventPublisher eventPublisher) {
        this.requisitionRepository = requisitionRepository;
        this.clientDemandService = clientDemandService;
        this.tenantContext = tenantContext;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Requisition createFromDemand(UUID organizationId, UUID scopedClientId, UUID clientDemandId, UUID costCenterId,
                                         UUID roleTaxonomyId, UUID hiringManagerId, UUID createdById, String jdText) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        UUID demandClientId = clientDemandService.getDemand(organizationId, scopedClientId, clientDemandId).getClientId();
        Requisition requisition = requisitionRepository.save(
                new Requisition(organizationId, clientDemandId, demandClientId, costCenterId, roleTaxonomyId, hiringManagerId, createdById, jdText));
        clientDemandService.markRequisitionCreated(organizationId, clientDemandId);
        eventPublisher.publishRequisitionCreated(organizationId, clientDemandId, requisition.getId(), hiringManagerId, demandClientId);
        return requisition;
    }

    @Transactional
    public Requisition updateStatus(UUID organizationId, UUID scopedClientId, UUID requisitionId, RequisitionStatus status) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        Requisition requisition = requisitionRepository.findById(requisitionId)
                .orElseThrow(() -> new NoSuchElementException("Requisition not found: " + requisitionId));
        requisition.setStatus(status);
        return requisition;
    }

    @Transactional(readOnly = true)
    public List<Requisition> listRequisitions(UUID organizationId, UUID scopedClientId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        return requisitionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Requisition getRequisition(UUID organizationId, UUID scopedClientId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        return requisitionRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Requisition not found: " + id));
    }

    @Transactional
    public Requisition updateRequisition(UUID organizationId, UUID scopedClientId, UUID id, UUID hiringManagerId,
                                          String jdText, UUID costCenterId, UUID roleTaxonomyId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        Requisition requisition = requisitionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Requisition not found: " + id));
        if (hiringManagerId != null) {
            requisition.setHiringManagerId(hiringManagerId);
        }
        if (jdText != null) {
            requisition.setJdText(jdText);
        }
        if (costCenterId != null) {
            requisition.setCostCenterId(costCenterId);
        }
        if (roleTaxonomyId != null) {
            requisition.setRoleTaxonomyId(roleTaxonomyId);
        }
        return requisition;
    }

    @Transactional
    public void deleteRequisition(UUID organizationId, UUID scopedClientId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        Requisition requisition = requisitionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Requisition not found: " + id));
        if (requisition.getStatus() != RequisitionStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot delete requisition — only DRAFT requisitions can be deleted (current status: "
                    + requisition.getStatus() + ")");
        }
        requisitionRepository.delete(requisition);
    }
}
