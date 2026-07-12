package com.meridian.analytics.repository;

import com.meridian.analytics.domain.ScreeningRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScreeningRecordRepository extends JpaRepository<ScreeningRecord, UUID> {

    Optional<ScreeningRecord> findByApplicationId(UUID applicationId);

    @Query("SELECT s FROM ScreeningRecord s WHERE s.organizationId = :organizationId")
    List<ScreeningRecord> findByOrganizationId(@Param("organizationId") UUID organizationId);
}
