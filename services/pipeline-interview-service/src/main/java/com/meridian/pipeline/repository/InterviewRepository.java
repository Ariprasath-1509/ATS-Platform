package com.meridian.pipeline.repository;

import com.meridian.pipeline.domain.Interview;
import com.meridian.pipeline.domain.InterviewStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface InterviewRepository extends JpaRepository<Interview, UUID> {
    List<Interview> findByApplicationId(UUID applicationId);

    List<Interview> findByPanelistIdAndStatus(UUID panelistId, InterviewStatus status);

    @Query(value = """
            SELECT * FROM interviews
            WHERE (CAST(:from AS timestamptz) IS NULL OR created_at >= CAST(:from AS timestamptz))
              AND (CAST(:to AS timestamptz) IS NULL OR created_at <= CAST(:to AS timestamptz))
            ORDER BY created_at DESC
            """, nativeQuery = true)
    List<Interview> findForReport(@Param("from") Instant from, @Param("to") Instant to, Pageable pageable);
}
