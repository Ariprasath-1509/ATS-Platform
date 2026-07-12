package com.meridian.htd.service;

import com.meridian.htd.domain.HtdDeploymentRecord;
import com.meridian.htd.domain.HtdProfileShare;
import com.meridian.htd.domain.HtdRfdResource;
import com.meridian.htd.domain.HtdResourceStage;
import com.meridian.htd.domain.ProfileShareStatus;
import com.meridian.htd.domain.RfdResourceStatus;
import com.meridian.htd.event.EventPublisher;
import com.meridian.htd.repository.HtdDeploymentRecordRepository;
import com.meridian.htd.repository.HtdProfileShareRepository;
import com.meridian.htd.repository.HtdRfdResourceRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class DeploymentService {

    private final HtdDeploymentRecordRepository deploymentRecordRepository;
    private final HtdProfileShareRepository profileShareRepository;
    private final HtdRfdResourceRepository rfdResourceRepository;
    private final BatchResourceService batchResourceService;
    private final TenantContext tenantContext;
    private final EventPublisher eventPublisher;

    public DeploymentService(HtdDeploymentRecordRepository deploymentRecordRepository,
                              HtdProfileShareRepository profileShareRepository,
                              HtdRfdResourceRepository rfdResourceRepository,
                              BatchResourceService batchResourceService,
                              TenantContext tenantContext,
                              EventPublisher eventPublisher) {
        this.deploymentRecordRepository = deploymentRecordRepository;
        this.profileShareRepository = profileShareRepository;
        this.rfdResourceRepository = rfdResourceRepository;
        this.batchResourceService = batchResourceService;
        this.tenantContext = tenantContext;
        this.eventPublisher = eventPublisher;
    }

    /**
     * The one action that closes out the whole HTD lifecycle: creates the
     * deployment record, flips the RFD resource to DEPLOYED (blocking any
     * further profile shares — see ProfileShareService), and flips the batch
     * resource's stage to DEPLOYED through the same forward-only state
     * machine built in Phase 2a (RFD -> DEPLOYED is legal; anything else,
     * including trying to deploy a resource never marked ready, is rejected
     * there).
     */
    @Transactional
    public HtdDeploymentRecord recordDeployment(UUID organizationId, UUID profileShareId, UUID clientId, BigDecimal billingRate) {
        tenantContext.applyCurrentOrg(organizationId);

        HtdProfileShare profileShare = profileShareRepository.findById(profileShareId)
                .orElseThrow(() -> new NoSuchElementException("Profile share not found: " + profileShareId));

        HtdRfdResource rfdResource = rfdResourceRepository.findById(profileShare.getRfdResourceId())
                .orElseThrow(() -> new NoSuchElementException("RFD resource not found: " + profileShare.getRfdResourceId()));
        if (rfdResource.getStatus() == RfdResourceStatus.DEPLOYED) {
            throw new IllegalArgumentException("RFD resource " + rfdResource.getId() + " is already deployed");
        }

        HtdDeploymentRecord record = deploymentRecordRepository.save(
                new HtdDeploymentRecord(organizationId, profileShareId, clientId, billingRate));

        rfdResource.setStatus(RfdResourceStatus.DEPLOYED);
        profileShare.setStatus(ProfileShareStatus.DEPLOYED);
        var deployedResource = batchResourceService.updateStage(organizationId, rfdResource.getBatchResourceId(), HtdResourceStage.DEPLOYED);

        UUID recipientId = batchResourceService.getBatchRcManagerId(organizationId, rfdResource.getBatchResourceId());
        eventPublisher.publishResourceDeployed(organizationId, recipientId, rfdResource.getBatchResourceId(), deployedResource.getCandidateId(), clientId);

        return record;
    }

    @Transactional(readOnly = true)
    public List<HtdDeploymentRecord> listAll(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return deploymentRecordRepository.findAll();
    }
}
