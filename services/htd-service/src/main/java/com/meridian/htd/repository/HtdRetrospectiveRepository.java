package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdRetrospective;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HtdRetrospectiveRepository extends JpaRepository<HtdRetrospective, UUID> {
    List<HtdRetrospective> findByBatchId(UUID batchId);

    Optional<HtdRetrospective> findByBatchIdAndMonthKey(UUID batchId, String monthKey);
}
