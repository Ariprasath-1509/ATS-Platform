package com.meridian.analytics.repository;

import com.meridian.analytics.domain.AcceptedOfferRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AcceptedOfferRecordRepository extends JpaRepository<AcceptedOfferRecord, UUID> {

    Optional<AcceptedOfferRecord> findByOfferId(UUID offerId);

    @Query("SELECT a FROM AcceptedOfferRecord a WHERE a.organizationId = :organizationId")
    List<AcceptedOfferRecord> findByOrganizationId(@Param("organizationId") UUID organizationId);
}
