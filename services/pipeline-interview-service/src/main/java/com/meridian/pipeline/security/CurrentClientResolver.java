package com.meridian.pipeline.security;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/** Reads the {@code client_id} claim Keycloak stamps only onto CLIENT-role tokens. Empty for every staff token. */
@Component
public class CurrentClientResolver {

    public Optional<UUID> resolve(Jwt jwt) {
        String clientId = jwt.getClaimAsString("client_id");
        if (clientId == null || clientId.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(UUID.fromString(clientId));
    }
}
