package com.meridian.offer.repository;

import com.meridian.offer.domain.BgvCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BgvCaseRepository extends JpaRepository<BgvCase, UUID> {
    Optional<BgvCase> findByOfferId(UUID offerId);
}
