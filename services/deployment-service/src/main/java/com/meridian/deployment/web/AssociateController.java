package com.meridian.deployment.web;

import com.meridian.deployment.security.CurrentOrgResolver;
import com.meridian.deployment.service.AssociateService;
import com.meridian.deployment.web.dto.AssociateDtos.AssociateResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only — the associate registry is a Kafka read-model
 * (see {@link com.meridian.deployment.event.AssociateEventListener}), not something
 * created via REST.
 */
@RestController
@RequestMapping("/api/deployment/associates")
public class AssociateController {

    private final AssociateService associateService;
    private final CurrentOrgResolver currentOrgResolver;

    public AssociateController(AssociateService associateService, CurrentOrgResolver currentOrgResolver) {
        this.associateService = associateService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN')")
    public List<AssociateResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return associateService.listAssociates(currentOrgResolver.resolve(jwt)).stream()
                .map(AssociateResponse::from).toList();
    }
}
