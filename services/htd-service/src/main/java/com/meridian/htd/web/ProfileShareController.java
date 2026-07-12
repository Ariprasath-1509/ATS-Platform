package com.meridian.htd.web;

import com.meridian.htd.security.CurrentClientResolver;
import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.ProfileShareService;
import com.meridian.htd.web.dto.ProfileShareDtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/htd/profile-shares")
public class ProfileShareController {

    private final ProfileShareService profileShareService;
    private final CurrentOrgResolver currentOrgResolver;
    private final CurrentClientResolver currentClientResolver;

    public ProfileShareController(ProfileShareService profileShareService, CurrentOrgResolver currentOrgResolver,
                                   CurrentClientResolver currentClientResolver) {
        this.profileShareService = profileShareService;
        this.currentOrgResolver = currentOrgResolver;
        this.currentClientResolver = currentClientResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER')")
    public ResponseEntity<ProfileShareResponse> share(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ShareProfileRequest request) {
        var share = profileShareService.shareProfile(currentOrgResolver.resolve(jwt), request.rfdResourceId(), request.demandId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ProfileShareResponse.from(share));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','CLIENT')")
    public ProfileShareResponse updateStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                              @Valid @RequestBody UpdateShareStatusRequest request) {
        return ProfileShareResponse.from(profileShareService.updateStatus(
                currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null), id, request.status()));
    }

    @GetMapping
    public List<ProfileShareResponse> list(@AuthenticationPrincipal Jwt jwt, @RequestParam UUID rfdResourceId) {
        return profileShareService.listByRfdResource(currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null), rfdResourceId)
                .stream().map(ProfileShareResponse::from).toList();
    }

    @GetMapping("/by-demand/{demandId}")
    public List<ProfileShareResponse> listByDemand(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID demandId) {
        return profileShareService.listByDemand(currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null), demandId)
                .stream().map(ProfileShareResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ProfileShareResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return ProfileShareResponse.from(profileShareService.getById(currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null), id));
    }
}
