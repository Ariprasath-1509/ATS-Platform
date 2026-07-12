package com.meridian.htd.web.dto;

import com.meridian.htd.domain.HtdProfileShare;
import com.meridian.htd.domain.ProfileShareStatus;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class ProfileShareDtos {

    private ProfileShareDtos() {
    }

    public record ShareProfileRequest(@NotNull UUID rfdResourceId, @NotNull UUID demandId) {
    }

    public record UpdateShareStatusRequest(@NotNull ProfileShareStatus status) {
    }

    public record ProfileShareResponse(UUID id, UUID rfdResourceId, UUID demandId, ProfileShareStatus status,
                                        Instant sharedAt, Instant createdAt) {
        public static ProfileShareResponse from(HtdProfileShare s) {
            return new ProfileShareResponse(s.getId(), s.getRfdResourceId(), s.getDemandId(), s.getStatus(), s.getSharedAt(), s.getCreatedAt());
        }
    }
}
