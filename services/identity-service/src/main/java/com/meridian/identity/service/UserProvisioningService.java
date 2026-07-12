package com.meridian.identity.service;

import com.meridian.identity.domain.AppUser;
import com.meridian.identity.domain.AtsRole;
import com.meridian.identity.domain.UserStatus;
import com.meridian.identity.event.EventPublisher;
import com.meridian.identity.repository.AppUserRepository;
import com.meridian.identity.security.TenantContext;
import jakarta.ws.rs.core.Response;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Keycloak owns authentication; this service provisions both halves of a user
 * in one call — the Keycloak identity (credentials, realm role) and the local
 * {@link AppUser} row (org membership) that the RLS policy actually protects.
 */
@Service
public class UserProvisioningService {

    private final Keycloak keycloakAdminClient;
    private final AppUserRepository appUserRepository;
    private final TenantContext tenantContext;
    private final EventPublisher eventPublisher;
    private final String realmName;

    public UserProvisioningService(Keycloak keycloakAdminClient,
                                    AppUserRepository appUserRepository,
                                    TenantContext tenantContext,
                                    EventPublisher eventPublisher,
                                    com.meridian.identity.config.KeycloakAdminProperties keycloakAdminProperties) {
        this.keycloakAdminClient = keycloakAdminClient;
        this.appUserRepository = appUserRepository;
        this.tenantContext = tenantContext;
        this.eventPublisher = eventPublisher;
        this.realmName = keycloakAdminProperties.realm();
    }

    @Transactional
    public AppUser provisionUser(UUID organizationId, String email, String displayName, AtsRole role,
                                  String temporaryPassword, UUID clientId) {
        tenantContext.applyCurrentOrg(organizationId);

        if (role == AtsRole.CLIENT && clientId == null) {
            throw new IllegalArgumentException("clientId is required when provisioning a CLIENT-role user");
        }

        RealmResource realm = keycloakAdminClient.realm(realmName);
        UUID keycloakId = createKeycloakUser(realm, organizationId, email, displayName, temporaryPassword, clientId);
        assignRealmRole(realm, keycloakId, role);

        AppUser appUser = new AppUser(organizationId, keycloakId, email, displayName, role, clientId);
        AppUser saved = appUserRepository.save(appUser);

        eventPublisher.publishUserProvisioned(organizationId, keycloakId, email, displayName, role.name());

        return saved;
    }

    @Transactional(readOnly = true)
    public List<AppUser> listUsers(UUID organizationId) {
        tenantContext.applyCurrentOrg(organizationId);
        return appUserRepository.findAll();
    }

    @Transactional(readOnly = true)
    public AppUser getUser(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        return appUserRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + id));
    }

    /**
     * Partial update — only non-null fields are applied. Keeps the local
     * {@link AppUser} row and the Keycloak identity in sync in one transaction,
     * mirroring what {@link #provisionUser} does on create.
     */
    @Transactional
    public AppUser updateUser(UUID organizationId, UUID id, String displayName, AtsRole role, UUID clientId, UserStatus status) {
        tenantContext.applyCurrentOrg(organizationId);
        AppUser user = appUserRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + id));

        AtsRole effectiveRole = role != null ? role : user.getRole();
        UUID effectiveClientId = clientId != null ? clientId : user.getClientId();
        if (effectiveRole == AtsRole.CLIENT && effectiveClientId == null) {
            throw new IllegalArgumentException("clientId is required for a CLIENT-role user");
        }

        RealmResource realm = keycloakAdminClient.realm(realmName);
        UserResource userResource = realm.users().get(user.getKeycloakId().toString());
        UserRepresentation kcUser = userResource.toRepresentation();
        boolean kcDirty = false;

        if (displayName != null && !displayName.equals(user.getDisplayName())) {
            String[] nameParts = displayName.trim().split("\\s+", 2);
            kcUser.setFirstName(nameParts[0]);
            kcUser.setLastName(nameParts.length > 1 ? nameParts[1] : "");
            user.setDisplayName(displayName);
            kcDirty = true;
        }
        if (clientId != null && !clientId.equals(user.getClientId())) {
            var attributes = kcUser.getAttributes() != null ? kcUser.getAttributes() : new HashMap<String, List<String>>();
            attributes.put("client_id", List.of(clientId.toString()));
            kcUser.setAttributes(attributes);
            user.setClientId(clientId);
            kcDirty = true;
        }
        if (status != null && status != user.getStatus()) {
            kcUser.setEnabled(status == UserStatus.ACTIVE);
            user.setStatus(status);
            kcDirty = true;
        }
        if (kcDirty) {
            userResource.update(kcUser);
        }

        if (role != null && role != user.getRole()) {
            var realmLevelRoles = userResource.roles().realmLevel();
            realmLevelRoles.remove(List.of(realm.roles().get(user.getRole().name()).toRepresentation()));
            realmLevelRoles.add(List.of(realm.roles().get(role.name()).toRepresentation()));
            user.setRole(role);
        }

        return user;
    }

    /**
     * Soft-delete: disables the Keycloak identity and marks the local row
     * SUSPENDED rather than removing it — {@code AppUser.id} is referenced as
     * an actor/owner foreign key (createdById, ownerId, approverId, ...) across
     * every other service, so a hard delete would orphan those references.
     */
    @Transactional
    public void deactivateUser(UUID organizationId, UUID id) {
        tenantContext.applyCurrentOrg(organizationId);
        AppUser user = appUserRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + id));

        RealmResource realm = keycloakAdminClient.realm(realmName);
        UserResource userResource = realm.users().get(user.getKeycloakId().toString());
        UserRepresentation kcUser = userResource.toRepresentation();
        kcUser.setEnabled(false);
        userResource.update(kcUser);

        user.setStatus(UserStatus.SUSPENDED);
    }

    private UUID createKeycloakUser(RealmResource realm, UUID organizationId, String email, String displayName,
                                     String temporaryPassword, UUID clientId) {
        UserRepresentation userRep = new UserRepresentation();
        userRep.setUsername(email);
        userRep.setEmail(email);
        userRep.setEnabled(true);
        userRep.setEmailVerified(true);

        String[] nameParts = displayName.trim().split("\\s+", 2);
        userRep.setFirstName(nameParts[0]);
        userRep.setLastName(nameParts.length > 1 ? nameParts[1] : "");

        // Read by the "org_id" protocol mapper (see infra/keycloak/meridian-realm.json)
        // so every issued token carries the tenant directly -- no other service
        // needs to call back to identity-service just to learn the caller's org.
        // "client_id" (read by the "client-id-mapper") is only set for CLIENT-role
        // users -- it's what lets client-demand-service's per-client RLS policy
        // scope a client-company user to their own rows.
        var attributes = new HashMap<String, List<String>>();
        attributes.put("organization_id", List.of(organizationId.toString()));
        if (clientId != null) {
            attributes.put("client_id", List.of(clientId.toString()));
        }
        userRep.setAttributes(attributes);

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(temporaryPassword);
        credential.setTemporary(true);
        userRep.setCredentials(List.of(credential));

        try (Response response = realm.users().create(userRep)) {
            if (response.getStatus() != 201) {
                throw new IllegalStateException(
                        "Keycloak user creation failed for " + email + ": HTTP " + response.getStatus());
            }
            return UUID.fromString(CreatedResponseUtil.getCreatedId(response));
        }
    }

    private void assignRealmRole(RealmResource realm, UUID keycloakId, AtsRole role) {
        RoleRepresentation roleRep = realm.roles().get(role.name()).toRepresentation();
        realm.users().get(keycloakId.toString()).roles().realmLevel().add(List.of(roleRep));
    }
}
