package com.meridian.notification.security;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Reads the JWT's {@code sub} claim — the same Keycloak user id every producer service uses as an event's recipientId. */
@Component
public class CurrentUserResolver {

    public UUID resolve(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
