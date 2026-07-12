package com.meridian.deployment.repository;

import com.meridian.deployment.domain.Associate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AssociateRepository extends JpaRepository<Associate, UUID> {
    Optional<Associate> findByCandidateId(UUID candidateId);
}
