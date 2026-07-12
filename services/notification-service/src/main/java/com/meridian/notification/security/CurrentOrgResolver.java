package com.meridian.notification.security;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Reads the {@code org_id} claim Keycloak stamps onto every token — no network call to identity-service needed. */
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
