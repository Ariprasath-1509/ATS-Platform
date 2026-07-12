package com.meridian.htd.service;

import com.meridian.htd.domain.DocumentType;
import com.meridian.htd.domain.HtdResourceDocument;
import com.meridian.htd.repository.HtdResourceDocumentRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ResourceDocumentService {

    private final HtdResourceDocumentRepository resourceDocumentRepository;
    private final TenantContext tenantContext;

    public ResourceDocumentService(HtdResourceDocumentRepository resourceDocumentRepository, TenantContext tenantContext) {
        this.resourceDocumentRepository = resourceDocumentRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public HtdResourceDocument addDocument(UUID organizationId, UUID batchResourceId, DocumentType documentType,
                                            String fileReference, UUID uploadedById) {
        tenantContext.applyCurrentOrg(organizationId);
        return resourceDocumentRepository.save(
                new HtdResourceDocument(organizationId, batchResourceId, documentType, fileReference, uploadedById));
    }

    @Transactional(readOnly = true)
    public List<HtdResourceDocument> listByBatchResource(UUID organizationId, UUID batchResourceId) {
        tenantContext.applyCurrentOrg(organizationId);
        return resourceDocumentRepository.findByBatchResourceId(batchResourceId);
    }
}
