package com.meridian.pipeline.web;

import com.meridian.pipeline.security.CurrentClientResolver;
import com.meridian.pipeline.security.CurrentOrgResolver;
import com.meridian.pipeline.service.ApplicationService;
import com.meridian.pipeline.web.dto.ApplicationDtos.*;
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
@RequestMapping("/api/pipeline/applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final CurrentOrgResolver currentOrgResolver;
    private final CurrentClientResolver currentClientResolver;

    public ApplicationController(ApplicationService applicationService, CurrentOrgResolver currentOrgResolver,
                                  CurrentClientResolver currentClientResolver) {
        this.applicationService = applicationService;
        this.currentOrgResolver = currentOrgResolver;
        this.currentClientResolver = currentClientResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','HIRING_MANAGER')")
    public ResponseEntity<ApplicationResponse> submit(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SubmitApplicationRequest request) {
        var application = applicationService.submit(currentOrgResolver.resolve(jwt), request.candidateId(),
                request.requisitionId(), request.submittedById());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApplicationResponse.from(application));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','RC_MANAGER','HIRING_MANAGER')")
    public ApplicationResponse updateStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                             @Valid @RequestBody UpdateStatusRequest request) {
        return ApplicationResponse.from(applicationService.updateStatus(
                currentOrgResolver.resolve(jwt), id, request.status(), request.actorId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','HIRING_MANAGER')")
    public ApplicationResponse withdraw(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestParam UUID actorId) {
        return ApplicationResponse.from(applicationService.withdraw(currentOrgResolver.resolve(jwt), id, actorId));
    }

    @GetMapping
    public List<ApplicationResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return applicationService.listApplications(currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null))
                .stream().map(ApplicationResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ApplicationResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return ApplicationResponse.from(applicationService.getApplication(
                currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null), id));
    }

    @PatchMapping("/{id}/share-with-client")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER','RECRUITER')")
    public ApplicationResponse shareWithClient(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                                @Valid @RequestBody ShareWithClientRequest request) {
        return ApplicationResponse.from(applicationService.shareWithClient(
                currentOrgResolver.resolve(jwt), id, request.sharedById()));
    }

    @PatchMapping("/{id}/client-feedback")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER','CLIENT')")
    public ApplicationResponse clientFeedback(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                               @Valid @RequestBody ClientFeedbackRequest request) {
        return ApplicationResponse.from(applicationService.recordClientFeedback(
                currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null), id,
                request.outcome(), request.notes(), request.actorId()));
    }

    @GetMapping("/{id}/history")
    public List<ApplicationHistoryResponse> history(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return applicationService.getHistory(currentOrgResolver.resolve(jwt), id).stream().map(ApplicationHistoryResponse::from).toList();
    }

    @PostMapping("/{id}/screen")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','RC_MANAGER','HIRING_MANAGER')")
    public ScreeningResultResponse screen(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                           @Valid @RequestBody ScreenApplicationRequest request) {
        return ScreeningResultResponse.from(applicationService.screen(
                currentOrgResolver.resolve(jwt), id, request.resumeText(), request.jdText()));
    }
}
