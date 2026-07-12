package com.meridian.identity.web.dto;

import com.meridian.identity.domain.AtsRole;
import com.meridian.identity.domain.UserStatus;

import java.util.UUID;

public record UpdateUserRequest(
        String displayName,
        AtsRole role,
        UUID clientId,
        UserStatus status
) {
}
