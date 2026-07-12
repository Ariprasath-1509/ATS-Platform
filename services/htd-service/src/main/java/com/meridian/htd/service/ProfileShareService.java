package com.meridian.htd.service;

import com.meridian.htd.domain.HtdProfileShare;
import com.meridian.htd.domain.HtdRfdResource;
import com.meridian.htd.domain.ProfileShareStatus;
import com.meridian.htd.domain.RfdResourceStatus;
import com.meridian.htd.repository.HtdProfileShareRepository;
import com.meridian.htd.repository.HtdRfdResourceRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

@Service
public class ProfileShareService {

    /** The only transitions a CLIENT-scoped caller may drive -- SHARED/DEPLOYED remain staff/system-only. */
    private static final Set<ProfileShareStatus> CLIENT_ALLOWED_STATUSES =
            Set.of(ProfileShareStatus.CLIENT_INTERESTED, ProfileShareStatus.CLIENT_REJECTED);

    private final HtdProfileShareRepository profileShareRepository;
    private final HtdRfdResourceRepository rfdResourceRepository;
    private final TenantContext tenantContext;
    private final DemandClientMirrorService demandClientMirrorService;

    public ProfileShareService(HtdProfileShareRepository profileShareRepository, HtdRfdResourceRepository rfdResourceRepository,
                                TenantContext tenantContext, DemandClientMirrorService demandClientMirrorService) {
        this.profileShareRepository = profileShareRepository;
        this.rfdResourceRepository = rfdResourceRepository;
        this.tenantContext = tenantContext;
        this.demandClientMirrorService = demandClientMirrorService;
    }

    /** A resource may be shared against several demands at once (AVAILABLE or already SHARED); once DEPLOYED, no more shares. */
    @Transactional
    public HtdProfileShare shareProfile(UUID organizationId, UUID rfdResourceId, UUID demandId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(null);

        HtdRfdResource rfdResource = rfdResourceRepository.findById(rfdResourceId)
                .orElseThrow(() -> new NoSuchElementException("RFD resource not found: " + rfdResourceId));
        if (rfdResource.getStatus() == RfdResourceStatus.DEPLOYED) {
            throw new IllegalArgumentException("RFD resource " + rfdResourceId + " is already deployed and cannot be shared further");
        }
        if (rfdResource.getStatus() == RfdResourceStatus.AVAILABLE) {
            rfdResource.setStatus(RfdResourceStatus.SHARED);
        }

        UUID clientId = demandClientMirrorService.resolveClientId(organizationId, demandId).orElse(null);
        return profileShareRepository.save(new HtdProfileShare(organizationId, rfdResourceId, demandId, clientId));
    }

    @Transactional
    public HtdProfileShare updateStatus(UUID organizationId, UUID scopedClientId, UUID profileShareId, ProfileShareStatus status) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);

        if (scopedClientId != null && !CLIENT_ALLOWED_STATUSES.contains(status)) {
            throw new IllegalArgumentException("CLIENT-role callers may only set CLIENT_INTERESTED or CLIENT_REJECTED");
        }

        HtdProfileShare share = getOrThrow(profileShareId);
        share.setStatus(status);
        return share;
    }

    @Transactional(readOnly = true)
    public List<HtdProfileShare> listByRfdResource(UUID organizationId, UUID scopedClientId, UUID rfdResourceId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        return profileShareRepository.findByRfdResourceId(rfdResourceId);
    }

    @Transactional(readOnly = true)
    public List<HtdProfileShare> listByDemand(UUID organizationId, UUID scopedClientId, UUID demandId) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        return profileShareRepository.findByDemandId(demandId);
    }

    @Transactional(readOnly = true)
    public HtdProfileShare getById(UUID organizationId, UUID scopedClientId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        tenantContext.applyCurrentClient(scopedClientId);
        return getOrThrow(id);
    }

    private HtdProfileShare getOrThrow(UUID id) {
        return profileShareRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Profile share not found: " + id));
    }
}
