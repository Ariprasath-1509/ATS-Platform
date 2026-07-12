package com.meridian.performance.service;

import com.meridian.performance.domain.Certification;
import com.meridian.performance.repository.CertificationRepository;
import com.meridian.performance.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class CertificationService {

    private final CertificationRepository certificationRepository;
    private final TenantContext tenantContext;

    public CertificationService(CertificationRepository certificationRepository, TenantContext tenantContext) {
        this.certificationRepository = certificationRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public Certification createCertification(UUID organizationId, UUID associateId, String name, String issuer, LocalDate validUntil) {
        tenantContext.applyCurrentOrg(organizationId);
        return certificationRepository.save(new Certification(organizationId, associateId, name, issuer, validUntil));
    }

    @Transactional(readOnly = true)
    public List<Certification> listCertifications(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return certificationRepository.findAll();
    }
}
