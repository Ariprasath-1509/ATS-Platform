package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdResumeMilestone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface HtdResumeMilestoneRepository extends JpaRepository<HtdResumeMilestone, UUID> {
    Optional<HtdResumeMilestone> findByBatchResourceId(UUID batchResourceId);
}
