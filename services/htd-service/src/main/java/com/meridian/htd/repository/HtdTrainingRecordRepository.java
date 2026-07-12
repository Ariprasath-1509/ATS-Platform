package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdTrainingRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HtdTrainingRecordRepository extends JpaRepository<HtdTrainingRecord, UUID> {
    List<HtdTrainingRecord> findByBatchResourceId(UUID batchResourceId);
}
