package com.meridian.pipeline.repository;

import com.meridian.pipeline.domain.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ApplicationRepository extends JpaRepository<Application, UUID> {
    Optional<Application> findByCandidateIdAndRequisitionId(UUID candidateId, UUID requisitionId);
}
