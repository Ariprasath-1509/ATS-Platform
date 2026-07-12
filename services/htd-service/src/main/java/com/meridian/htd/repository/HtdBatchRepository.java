package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface HtdBatchRepository extends JpaRepository<HtdBatch, UUID> {
}
