package com.meridian.htd.service;

import com.meridian.htd.domain.HtdOnboardingChecklistItem;
import com.meridian.htd.repository.HtdOnboardingChecklistItemRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class OnboardingChecklistService {

    private final HtdOnboardingChecklistItemRepository checklistItemRepository;
    private final TenantContext tenantContext;

    public OnboardingChecklistService(HtdOnboardingChecklistItemRepository checklistItemRepository, TenantContext tenantContext) {
        this.checklistItemRepository = checklistItemRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public HtdOnboardingChecklistItem createItem(UUID organizationId, UUID batchResourceId, String itemName) {
        tenantContext.applyCurrentOrg(organizationId);
        return checklistItemRepository.save(new HtdOnboardingChecklistItem(organizationId, batchResourceId, itemName));
    }

    @Transactional
    public HtdOnboardingChecklistItem markComplete(UUID organizationId, UUID itemId) {
        tenantContext.applyCurrentOrg(organizationId);
        HtdOnboardingChecklistItem item = checklistItemRepository.findById(itemId)
                .orElseThrow(() -> new NoSuchElementException("Checklist item not found: " + itemId));
        item.markComplete();
        return item;
    }

    @Transactional(readOnly = true)
    public List<HtdOnboardingChecklistItem> listByBatchResource(UUID organizationId, UUID batchResourceId) {
        tenantContext.applyCurrentOrg(organizationId);
        return checklistItemRepository.findByBatchResourceId(batchResourceId);
    }
}
