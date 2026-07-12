package com.meridian.sourcing.repository;

import com.meridian.sourcing.domain.TalentPoolMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TalentPoolMemberRepository extends JpaRepository<TalentPoolMember, UUID> {
    List<TalentPoolMember> findByPoolId(UUID poolId);

    Optional<TalentPoolMember> findByPoolIdAndCandidateId(UUID poolId, UUID candidateId);

    void deleteByPoolId(UUID poolId);
}
