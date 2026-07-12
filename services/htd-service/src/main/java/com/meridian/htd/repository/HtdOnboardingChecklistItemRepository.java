package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdOnboardingChecklistItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HtdOnboardingChecklistItemRepository extends JpaRepository<HtdOnboardingChecklistItem, UUID> {
    List<HtdOnboardingChecklistItem> findByBatchResourceId(UUID batchResourceId);
}
