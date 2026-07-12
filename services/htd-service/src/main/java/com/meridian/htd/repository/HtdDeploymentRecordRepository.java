package com.meridian.htd.repository;

import com.meridian.htd.domain.HtdDeploymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface HtdDeploymentRecordRepository extends JpaRepository<HtdDeploymentRecord, UUID> {
}
