package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdRetrospectiveActionItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HtdRetrospectiveActionItemRepository extends JpaRepository<HtdRetrospectiveActionItem, UUID> {
    List<HtdRetrospectiveActionItem> findByRetrospectiveId(UUID retrospectiveId);
}
