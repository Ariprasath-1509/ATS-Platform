package com.meridian.sourcing.repository;

import com.meridian.sourcing.domain.Candidate;
import com.meridian.sourcing.domain.CandidateStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CandidateRepository extends JpaRepository<Candidate, UUID> {
    List<Candidate> findByDedupeHash(String dedupeHash);

    List<Candidate> findByStatus(CandidateStatus status, Pageable pageable);

    @org.springframework.data.jpa.repository.Query(
            "select c from Candidate c where c.id not in (select m.candidateId from TalentPoolMember m)")
    List<Candidate> findBench();
}
