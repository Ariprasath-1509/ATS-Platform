package com.meridian.offer.repository;

import com.meridian.offer.domain.BgvCheck;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BgvCheckRepository extends JpaRepository<BgvCheck, UUID> {
    List<BgvCheck> findByBgvCaseId(UUID bgvCaseId);
}
