package com.meridian.htd.web;

import com.meridian.htd.domain.RfdResourceStatus;
import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.RfdService;
import com.meridian.htd.web.dto.RfdDtos.*;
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
public class RfdController {

    private final RfdService rfdService;
    private final CurrentOrgResolver currentOrgResolver;

    public RfdController(RfdService rfdService, CurrentOrgResolver currentOrgResolver) {
        this.rfdService = rfdService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping("/api/htd/resources/{id}/mark-ready")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER')")
    public ResponseEntity<RfdResourceResponse> markReady(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                                          @RequestBody(required = false) MarkReadyRequest request) {
        String skillSummary = request != null ? request.skillSummary() : null;
        var rfdResource = rfdService.markReadyForDeployment(currentOrgResolver.resolve(jwt), id, skillSummary);
        return ResponseEntity.status(HttpStatus.CREATED).body(RfdResourceResponse.from(rfdResource));
    }

    @GetMapping("/api/htd/rfd-resources")
    public List<RfdResourceResponse> list(@AuthenticationPrincipal Jwt jwt, @RequestParam(required = false) RfdResourceStatus status) {
        return rfdService.listByStatus(currentOrgResolver.resolve(jwt), status).stream().map(RfdResourceResponse::from).toList();
    }

    @GetMapping("/api/htd/rfd-resources/{id}")
    public RfdResourceResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return RfdResourceResponse.from(rfdService.getById(currentOrgResolver.resolve(jwt), id));
    }
}
