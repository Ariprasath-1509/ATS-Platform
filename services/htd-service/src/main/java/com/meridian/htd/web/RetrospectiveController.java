package com.meridian.htd.web;

import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.RetrospectiveService;
import com.meridian.htd.web.dto.RetrospectiveDtos.*;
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
@RequestMapping("/api/htd/retrospectives")
public class RetrospectiveController {

    private final RetrospectiveService retrospectiveService;
    private final CurrentOrgResolver currentOrgResolver;

    public RetrospectiveController(RetrospectiveService retrospectiveService, CurrentOrgResolver currentOrgResolver) {
        this.retrospectiveService = retrospectiveService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','MENTOR')")
    public ResponseEntity<RetrospectiveResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateRetrospectiveRequest request) {
        var retro = retrospectiveService.createRetrospective(currentOrgResolver.resolve(jwt), request.batchId(),
                request.monthKey(), request.summary(), request.createdById());
        return ResponseEntity.status(HttpStatus.CREATED).body(RetrospectiveResponse.from(retro));
    }

    @GetMapping
    public List<RetrospectiveResponse> list(@AuthenticationPrincipal Jwt jwt, @RequestParam(required = false) UUID batchId) {
        return retrospectiveService.listByBatch(currentOrgResolver.resolve(jwt), batchId).stream().map(RetrospectiveResponse::from).toList();
    }

    @GetMapping("/{id}")
    public RetrospectiveResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return RetrospectiveResponse.from(retrospectiveService.getById(currentOrgResolver.resolve(jwt), id));
    }
}
