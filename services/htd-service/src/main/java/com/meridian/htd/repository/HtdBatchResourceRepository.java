package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdBatchResource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HtdBatchResourceRepository extends JpaRepository<HtdBatchResource, UUID> {
    List<HtdBatchResource> findByBatchId(UUID batchId);

    Optional<HtdBatchResource> findByBatchIdAndCandidateId(UUID batchId, UUID candidateId);
}
