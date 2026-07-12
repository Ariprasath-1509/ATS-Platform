package com.meridian.htd.web;

import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.BatchResourceService;
import com.meridian.htd.web.dto.BatchResourceDtos.*;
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
public class BatchResourceController {

    private final BatchResourceService batchResourceService;
    private final CurrentOrgResolver currentOrgResolver;

    public BatchResourceController(BatchResourceService batchResourceService, CurrentOrgResolver currentOrgResolver) {
        this.batchResourceService = batchResourceService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping("/api/htd/batches/{batchId}/resources")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','MENTOR')")
    public ResponseEntity<BatchResourceResponse> assign(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID batchId,
                                                         @Valid @RequestBody AssignResourceRequest request) {
        var resource = batchResourceService.assignToBatch(currentOrgResolver.resolve(jwt), batchId, request.candidateId());
        return ResponseEntity.status(HttpStatus.CREATED).body(BatchResourceResponse.from(resource));
    }

    @GetMapping("/api/htd/batches/{batchId}/resources")
    public List<BatchResourceResponse> listByBatch(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID batchId) {
        return batchResourceService.listByBatch(currentOrgResolver.resolve(jwt), batchId).stream()
                .map(BatchResourceResponse::from).toList();
    }

    @GetMapping("/api/htd/resources/{id}")
    public BatchResourceResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return BatchResourceResponse.from(batchResourceService.getResource(currentOrgResolver.resolve(jwt), id));
    }

    @PatchMapping("/api/htd/resources/{id}/stage")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','MENTOR')")
    public BatchResourceResponse updateStage(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                              @Valid @RequestBody UpdateStageRequest request) {
        return BatchResourceResponse.from(batchResourceService.updateStage(currentOrgResolver.resolve(jwt), id, request.stage()));
    }

    @PatchMapping("/api/htd/resources/{id}/scrum-team")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','MENTOR')")
    public BatchResourceResponse assignScrumTeam(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                                  @Valid @RequestBody AssignScrumTeamRequest request) {
        return BatchResourceResponse.from(batchResourceService.assignScrumTeam(currentOrgResolver.resolve(jwt), id, request.scrumTeamId()));
    }
}
