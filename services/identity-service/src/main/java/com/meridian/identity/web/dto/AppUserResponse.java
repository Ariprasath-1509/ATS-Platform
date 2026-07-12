package com.meridian.identity.web.dto;

import com.meridian.identity.domain.AppUser;
import com.meridian.identity.domain.AtsRole;
import com.meridian.identity.domain.UserStatus;

import java.time.Instant;
import java.util.UUID;

public record AppUserResponse(
        UUID id,
        UUID organizationId,
        String email,
        String displayName,
        AtsRole role,
        UUID clientId,
        UserStatus status,
        Instant createdAt
) {
    public static AppUserResponse from(AppUser user) {
        return new AppUserResponse(
                user.getId(), user.getOrganizationId(), user.getEmail(),
                user.getDisplayName(), user.getRole(), user.getClientId(), user.getStatus(), user.getCreatedAt());
    }
}
