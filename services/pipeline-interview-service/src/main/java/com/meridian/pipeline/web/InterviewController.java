package com.meridian.pipeline.web;

import com.meridian.pipeline.security.CurrentOrgResolver;
import com.meridian.pipeline.service.InterviewService;
import com.meridian.pipeline.web.dto.InterviewDtos.*;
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
@RequestMapping("/api/pipeline/interviews")
public class InterviewController {

    private final InterviewService interviewService;
    private final CurrentOrgResolver currentOrgResolver;

    public InterviewController(InterviewService interviewService, CurrentOrgResolver currentOrgResolver) {
        this.interviewService = interviewService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','HIRING_MANAGER')")
    public ResponseEntity<InterviewResponse> schedule(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ScheduleInterviewRequest request) {
        var interview = interviewService.scheduleInterview(currentOrgResolver.resolve(jwt), request.applicationId(),
                request.round(), request.panelistId(), request.scheduledAt(), request.durationMinutes());
        return ResponseEntity.status(HttpStatus.CREATED).body(InterviewResponse.from(interview));
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HIRING_MANAGER')")
    public InterviewResponse complete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                       @Valid @RequestBody CompleteInterviewRequest request) {
        return InterviewResponse.from(interviewService.complete(
                currentOrgResolver.resolve(jwt), id, request.outcome(), request.scorecardNotes(), request.candidateNps(), request.actorId()));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HIRING_MANAGER','RECRUITER')")
    public InterviewResponse cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return InterviewResponse.from(interviewService.cancel(currentOrgResolver.resolve(jwt), id));
    }

    @GetMapping
    public List<InterviewResponse> list(@AuthenticationPrincipal Jwt jwt,
                                         @RequestParam(required = false) UUID applicationId) {
        return interviewService.listInterviews(currentOrgResolver.resolve(jwt), applicationId).stream()
                .map(InterviewResponse::from).toList();
    }

    @GetMapping("/{id}")
    public InterviewResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return InterviewResponse.from(interviewService.getInterview(currentOrgResolver.resolve(jwt), id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','HIRING_MANAGER')")
    public InterviewResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody UpdateInterviewRequest request) {
        return InterviewResponse.from(interviewService.reschedule(
                currentOrgResolver.resolve(jwt), id, request.scheduledAt(), request.panelistId()));
    }
}
