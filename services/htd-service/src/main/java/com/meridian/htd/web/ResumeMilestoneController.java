package com.meridian.htd.web;

import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.ResumeMilestoneService;
import com.meridian.htd.web.dto.ResumeMilestoneDtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/htd/resume-milestones")
public class ResumeMilestoneController {

    private final ResumeMilestoneService resumeMilestoneService;
    private final CurrentOrgResolver currentOrgResolver;

    public ResumeMilestoneController(ResumeMilestoneService resumeMilestoneService, CurrentOrgResolver currentOrgResolver) {
        this.resumeMilestoneService = resumeMilestoneService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','MENTOR')")
    public ResponseEntity<MilestoneResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateMilestoneRequest request) {
        var milestone = resumeMilestoneService.createMilestone(currentOrgResolver.resolve(jwt), request.batchResourceId(), request.notes());
        return ResponseEntity.status(HttpStatus.CREATED).body(MilestoneResponse.from(milestone));
    }

    @PatchMapping("/{id}/finalize")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','MENTOR')")
    public MilestoneResponse finalizeMilestone(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return MilestoneResponse.from(resumeMilestoneService.markFinalized(currentOrgResolver.resolve(jwt), id));
    }

    @GetMapping
    public MilestoneResponse getByBatchResource(@AuthenticationPrincipal Jwt jwt, @RequestParam UUID batchResourceId) {
        return MilestoneResponse.from(resumeMilestoneService.getByBatchResource(currentOrgResolver.resolve(jwt), batchResourceId));
    }
}
