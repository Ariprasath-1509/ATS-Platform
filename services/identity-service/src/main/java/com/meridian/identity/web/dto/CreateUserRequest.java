package com.meridian.identity.web.dto;

import com.meridian.identity.domain.AtsRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateUserRequest(
        @NotBlank @Email String email,
        @NotBlank String displayName,
        @NotNull AtsRole role,
        @NotBlank @Size(min = 8, message = "temporaryPassword must be at least 8 characters") String temporaryPassword,
        UUID clientId
) {
}
