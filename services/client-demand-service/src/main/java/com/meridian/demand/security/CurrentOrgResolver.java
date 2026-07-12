package com.meridian.demand.security;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Reads the {@code org_id} claim Keycloak stamps onto every token (see
 * identity-service's UserProvisioningService + the realm's protocol mapper).
 * This is what lets this service scope every request without ever calling
 * identity-service over the network.
 */
@Component
public class CurrentOrgResolver {

    public UUID resolve(Jwt jwt) {
        String orgId = jwt.getClaimAsString("org_id");
        if (orgId == null || orgId.isBlank()) {
            throw new IllegalStateException("Token has no org_id claim — user was provisioned before tenant assignment or claim mapping is misconfigured");
        }
        return UUID.fromString(orgId);
    }
}
