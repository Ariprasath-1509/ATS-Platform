package com.meridian.htd.web;

import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.InterviewScheduleService;
import com.meridian.htd.web.dto.InterviewScheduleDtos.*;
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
@RequestMapping("/api/htd/interview-schedules")
public class InterviewScheduleController {

    private final InterviewScheduleService interviewScheduleService;
    private final CurrentOrgResolver currentOrgResolver;

    public InterviewScheduleController(InterviewScheduleService interviewScheduleService, CurrentOrgResolver currentOrgResolver) {
        this.interviewScheduleService = interviewScheduleService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER')")
    public ResponseEntity<InterviewScheduleResponse> schedule(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ScheduleInterviewRequest request) {
        var schedule = interviewScheduleService.schedule(currentOrgResolver.resolve(jwt), request.profileShareId(),
                request.clientId(), request.scheduledAt());
        return ResponseEntity.status(HttpStatus.CREATED).body(InterviewScheduleResponse.from(schedule));
    }

    @GetMapping
    public List<InterviewScheduleResponse> list(@AuthenticationPrincipal Jwt jwt, @RequestParam UUID profileShareId) {
        return interviewScheduleService.listByProfileShare(currentOrgResolver.resolve(jwt), profileShareId).stream()
                .map(InterviewScheduleResponse::from).toList();
    }
}
