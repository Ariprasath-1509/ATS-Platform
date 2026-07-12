package com.meridian.sourcing.web;

import com.meridian.sourcing.service.CandidateService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

/**
 * Cross-org admin action, same shape as identity-service's user provisioning:
 * orgId comes from the path, not the caller's JWT, since the bootstrap
 * SYS_ADMIN identity used to drive it has no home org of its own.
 */
@RestController
public class CandidateAdminController {

    private final CandidateService candidateService;

    public CandidateAdminController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @PostMapping("/api/sourcing/organizations/{orgId}/candidates/reindex")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public Map<String, Integer> reindex(@PathVariable UUID orgId) {
        int count = candidateService.reindexAll(orgId);
        return Map.of("republished", count);
    }
}
