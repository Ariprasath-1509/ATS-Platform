package com.meridian.htd.web;

import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.ScrumTeamService;
import com.meridian.htd.web.dto.ScrumTeamDtos.*;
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
@RequestMapping("/api/htd/scrum-teams")
public class ScrumTeamController {

    private final ScrumTeamService scrumTeamService;
    private final CurrentOrgResolver currentOrgResolver;

    public ScrumTeamController(ScrumTeamService scrumTeamService, CurrentOrgResolver currentOrgResolver) {
        this.scrumTeamService = scrumTeamService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','MENTOR')")
    public ResponseEntity<ScrumTeamResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateScrumTeamRequest request) {
        var team = scrumTeamService.createTeam(currentOrgResolver.resolve(jwt), request.batchId(), request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(ScrumTeamResponse.from(team));
    }

    @GetMapping
    public List<ScrumTeamResponse> list(@AuthenticationPrincipal Jwt jwt, @RequestParam UUID batchId) {
        return scrumTeamService.listByBatch(currentOrgResolver.resolve(jwt), batchId).stream().map(ScrumTeamResponse::from).toList();
    }
}
