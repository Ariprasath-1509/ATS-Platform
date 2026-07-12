package com.meridian.demand.security;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Reads the {@code client_id} claim Keycloak stamps only onto CLIENT-role
 * tokens (see identity-service's UserProvisioningService + the realm's
 * "client-id-mapper" protocol mapper). Empty for every staff token, which is
 * exactly what makes {@link TenantContext#applyCurrentClient} a no-op for
 * staff and a hard per-client filter for CLIENT-role callers.
 */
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
