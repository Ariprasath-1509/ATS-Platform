package com.meridian.htd.service;

import com.meridian.htd.domain.ActionItemStatus;
import com.meridian.htd.domain.HtdRetrospectiveActionItem;
import com.meridian.htd.repository.HtdRetrospectiveActionItemRepository;
import com.meridian.htd.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class ActionItemService {

    private final HtdRetrospectiveActionItemRepository actionItemRepository;
    private final TenantContext tenantContext;

    public ActionItemService(HtdRetrospectiveActionItemRepository actionItemRepository, TenantContext tenantContext) {
        this.actionItemRepository = actionItemRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional
    public HtdRetrospectiveActionItem createItem(UUID organizationId, UUID retrospectiveId, String description, UUID ownerId, LocalDate dueDate) {
        tenantContext.applyCurrentOrg(organizationId);
        return actionItemRepository.save(new HtdRetrospectiveActionItem(organizationId, retrospectiveId, description, ownerId, dueDate));
    }

    @Transactional
    public HtdRetrospectiveActionItem updateStatus(UUID organizationId, UUID itemId, ActionItemStatus status) {
        tenantContext.applyCurrentOrg(organizationId);
        HtdRetrospectiveActionItem item = actionItemRepository.findById(itemId)
                .orElseThrow(() -> new NoSuchElementException("Action item not found: " + itemId));
        item.setStatus(status);
        return item;
    }

    @Transactional(readOnly = true)
    public List<HtdRetrospectiveActionItem> listByRetrospective(UUID organizationId, UUID retrospectiveId) {
        tenantContext.applyCurrentOrg(organizationId);
        return actionItemRepository.findByRetrospectiveId(retrospectiveId);
    }
}
