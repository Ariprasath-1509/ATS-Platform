package com.meridian.offer.web;

import com.meridian.offer.security.CurrentOrgResolver;
import com.meridian.offer.service.BgvService;
import com.meridian.offer.web.dto.BgvDtos.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class BgvController {

    private final BgvService bgvService;
    private final CurrentOrgResolver currentOrgResolver;

    public BgvController(BgvService bgvService, CurrentOrgResolver currentOrgResolver) {
        this.bgvService = bgvService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @GetMapping("/api/offer/bgv-cases/{id}")
    public BgvCaseResponse getCase(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        UUID organizationId = currentOrgResolver.resolve(jwt);
        var bgvCase = bgvService.getCase(organizationId, id);
        var checks = bgvService.getChecks(organizationId, id);
        return BgvCaseResponse.from(bgvCase, checks);
    }

    @GetMapping("/api/offer/bgv-cases")
    public BgvCaseResponse getCaseByOffer(@AuthenticationPrincipal Jwt jwt, @RequestParam UUID offerId) {
        UUID organizationId = currentOrgResolver.resolve(jwt);
        var bgvCase = bgvService.getCaseByOfferId(organizationId, offerId);
        var checks = bgvService.getChecks(organizationId, bgvCase.getId());
        return BgvCaseResponse.from(bgvCase, checks);
    }

    @PatchMapping("/api/offer/bgv-checks/{id}/status")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN')")
    public BgvCheckResponse updateCheckStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                               @Valid @RequestBody UpdateCheckStatusRequest request) {
        return BgvCheckResponse.from(bgvService.updateCheckStatus(currentOrgResolver.resolve(jwt), id, request.status()));
    }
}
