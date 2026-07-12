package com.meridian.sourcing.web.dto;

import com.meridian.sourcing.domain.TalentPool;
import com.meridian.sourcing.domain.TalentPoolMember;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class PoolDtos {

    private PoolDtos() {
    }

    public record CreatePoolRequest(@NotBlank String name) {
    }

    public record UpdatePoolRequest(String name) {
    }

    public record TalentPoolResponse(UUID id, String name, Instant createdAt) {
        public static TalentPoolResponse from(TalentPool p) {
            return new TalentPoolResponse(p.getId(), p.getName(), p.getCreatedAt());
        }
    }

    public record AddMemberRequest(@NotNull UUID candidateId) {
    }

    public record TalentPoolMemberResponse(UUID id, UUID poolId, UUID candidateId, Instant addedAt) {
        public static TalentPoolMemberResponse from(TalentPoolMember m) {
            return new TalentPoolMemberResponse(m.getId(), m.getPoolId(), m.getCandidateId(), m.getAddedAt());
        }
    }
}
