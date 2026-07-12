package com.meridian.pipeline.repository;

import com.meridian.pipeline.domain.ApplicationHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ApplicationHistoryRepository extends JpaRepository<ApplicationHistory, UUID> {
    List<ApplicationHistory> findByApplicationIdOrderByOccurredAtAsc(UUID applicationId);
}
