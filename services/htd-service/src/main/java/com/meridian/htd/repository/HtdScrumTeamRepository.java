package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdScrumTeam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HtdScrumTeamRepository extends JpaRepository<HtdScrumTeam, UUID> {
    List<HtdScrumTeam> findByBatchId(UUID batchId);
}
