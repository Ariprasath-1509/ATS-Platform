package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdRfdResource;
import com.meridian.htd.domain.RfdResourceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HtdRfdResourceRepository extends JpaRepository<HtdRfdResource, UUID> {
    Optional<HtdRfdResource> findByBatchResourceId(UUID batchResourceId);

    List<HtdRfdResource> findByStatus(RfdResourceStatus status);
}
