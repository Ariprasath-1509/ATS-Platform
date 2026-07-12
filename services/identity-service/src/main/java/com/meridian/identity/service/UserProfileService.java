package com.meridian.identity.service;

import com.meridian.identity.domain.AppUser;
import com.meridian.identity.repository.AppUserRepository;
import com.meridian.identity.security.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class UserProfileService {

    private final AppUserRepository appUserRepository;
    private final TenantContext tenantContext;

    public UserProfileService(AppUserRepository appUserRepository, TenantContext tenantContext) {
        this.appUserRepository = appUserRepository;
        this.tenantContext = tenantContext;
    }

    @Transactional(readOnly = true)
    public AppUser getCurrentUser(UUID keycloakId) {
        tenantContext.applyCurrentKeycloakId(keycloakId);
        return appUserRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new NoSuchElementException(
                        "No local profile provisioned for Keycloak user " + keycloakId));
    }
}
