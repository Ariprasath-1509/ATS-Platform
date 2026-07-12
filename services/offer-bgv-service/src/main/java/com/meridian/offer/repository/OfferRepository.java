package com.meridian.offer.repository;

import com.meridian.offer.domain.Offer;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OfferRepository extends JpaRepository<Offer, UUID> {
    List<Offer> findByCandidateId(UUID candidateId);

    @Query(value = """
            SELECT * FROM offers
            WHERE (CAST(:from AS timestamptz) IS NULL OR created_at >= CAST(:from AS timestamptz))
              AND (CAST(:to AS timestamptz) IS NULL OR created_at <= CAST(:to AS timestamptz))
            ORDER BY created_at DESC
            """, nativeQuery = true)
    List<Offer> findForReport(@Param("from") Instant from, @Param("to") Instant to, Pageable pageable);
}
