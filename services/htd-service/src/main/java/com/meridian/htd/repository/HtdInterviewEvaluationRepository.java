package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdInterviewEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HtdInterviewEvaluationRepository extends JpaRepository<HtdInterviewEvaluation, UUID> {
    List<HtdInterviewEvaluation> findByBatchResourceId(UUID batchResourceId);
}
