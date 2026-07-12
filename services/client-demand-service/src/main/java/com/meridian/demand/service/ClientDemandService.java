package com.meridian.demand.service;

import com.meridian.demand.domain.ClientDemand;
import com.meridian.demand.domain.DemandStatus;
import com.meridian.demand.event.EventPublisher;
import com.meridian.demand.repository.ClientDemandRepository;
import com.meridian.demand.repository.DemandStatusCount;
import com.meridian.demand.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class ClientDemandService {

    private final ClientDemandRepository clientDemandRepository;
    private final TenantContext tenantContext;
    private final EventPublisher eventPublisher;

    public ClientDemandService(ClientDemandRepository clientDemandRepository, TenantContext tenantContext, EventPublisher eventPublisher) {
        this.clientDemandRepository = clientDemandRepository;
        this.tenantContext = tenantContext;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ClientDemand raiseDemand(UUID organizationId, UUID scopedClientId, String demandCode, UUID clientId, UUID projectId, UUID raisedById) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        ClientDemand demand = clientDemandRepository.save(new ClientDemand(organizationId, demandCode, clientId, projectId, raisedById));
        eventPublisher.publishDemandRaised(organizationId, demand.getId(), clientId);
        return demand;
    }

    @Transactional
    public ClientDemand assignRecruitmentTeam(UUID organizationId, UUID scopedClientId, UUID demandId, UUID rcManagerId, UUID rcLeadId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        ClientDemand demand = getOrThrow(demandId);
        demand.setAssignedRcManagerId(rcManagerId);
        demand.setAssignedRcLeadId(rcLeadId);
        demand.setStatus(DemandStatus.RC_ASSIGNED);
        eventPublisher.publishRequirementAssigned(organizationId, demandId, demand.getDemandCode(), rcManagerId, rcLeadId);
        return demand;
    }

    @Transactional
    public ClientDemand cancel(UUID organizationId, UUID scopedClientId, UUID demandId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        ClientDemand demand = getOrThrow(demandId);
        demand.setStatus(DemandStatus.CANCELLED);
        return demand;
    }

    @Transactional
    public void markRequisitionCreated(UUID organizationId, UUID demandId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(null);
        ClientDemand demand = getOrThrow(demandId);
        demand.setStatus(DemandStatus.REQUISITION_CREATED);
    }

    @Transactional(readOnly = true)
    public List<ClientDemand> listDemands(UUID organizationId, UUID scopedClientId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        return clientDemandRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ClientDemand getDemand(UUID organizationId, UUID scopedClientId, UUID demandId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        return getOrThrow(demandId);
    }

    /** Mirrors ats-portal's reportRequirementStatus -- a status-grouped count, no date filter. */
    @Transactional(readOnly = true)
    public List<DemandStatusCount> reportRequirementStatus(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(null);
        return clientDemandRepository.countByStatus(organizationId);
    }

    private ClientDemand getOrThrow(UUID demandId) {
        return clientDemandRepository.findById(demandId)
                .orElseThrow(() -> new NoSuchElementException("Client demand not found: " + demandId));
    }
}
