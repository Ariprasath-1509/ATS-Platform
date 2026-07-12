package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdProfileShare;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HtdProfileShareRepository extends JpaRepository<HtdProfileShare, UUID> {
    List<HtdProfileShare> findByRfdResourceId(UUID rfdResourceId);

    List<HtdProfileShare> findByDemandId(UUID demandId);
}
