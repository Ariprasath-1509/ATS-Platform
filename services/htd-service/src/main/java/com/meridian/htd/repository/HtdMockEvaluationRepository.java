package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdMockEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HtdMockEvaluationRepository extends JpaRepository<HtdMockEvaluation, UUID> {
    List<HtdMockEvaluation> findByBatchResourceId(UUID batchResourceId);
}
