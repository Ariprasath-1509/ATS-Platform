package com.meridian.performance.service;

import com.meridian.performance.domain.Recognition;
import com.meridian.performance.repository.RecognitionRepository;
import com.meridian.performance.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class RecognitionService {

    private final RecognitionRepository recognitionRepository;
    private final TenantContext tenantContext;

    public RecognitionService(RecognitionRepository recognitionRepository, TenantContext tenantContext) {
        this.recognitionRepository = recognitionRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public Recognition createRecognition(UUID organizationId, UUID giverId, UUID receiverId, UUID associateId, String message, Integer points) {
        tenantContext.applyCurrentOrg(organizationId);
        return recognitionRepository.save(new Recognition(organizationId, giverId, receiverId, associateId, message, points));
    }

    @Transactional(readOnly = true)
    public List<Recognition> listRecognitions(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return recognitionRepository.findAll();
    }
}
