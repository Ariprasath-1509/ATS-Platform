package com.meridian.performance.service;

import com.meridian.performance.domain.CareerPath;
import com.meridian.performance.repository.CareerPathRepository;
import com.meridian.performance.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class CareerPathService {

    private final CareerPathRepository careerPathRepository;
    private final TenantContext tenantContext;

    public CareerPathService(CareerPathRepository careerPathRepository, TenantContext tenantContext) {
        this.careerPathRepository = careerPathRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public CareerPath createCareerPath(UUID organizationId, UUID associateId, String targetRole, String skillGaps) {
        tenantContext.applyCurrentOrg(organizationId);
        return careerPathRepository.save(new CareerPath(organizationId, associateId, targetRole, skillGaps));
    }

    @Transactional
    public CareerPath updateCareerPath(UUID organizationId, UUID id, Integer progress, String skillGaps) {
        tenantContext.applyCurrentOrg(organizationId);
        CareerPath careerPath = careerPathRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Career path not found: " + id));
        if (progress != null) {
            careerPath.setProgress(progress);
        }
        if (skillGaps != null) {
            careerPath.setSkillGaps(skillGaps);
        }
        careerPath.setUpdatedAt(Instant.now());
        return careerPath;
    }

    @Transactional(readOnly = true)
    public List<CareerPath> listCareerPaths(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return careerPathRepository.findAll();
    }
}
