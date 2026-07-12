package com.meridian.offer.web;

import com.meridian.offer.security.CurrentOrgResolver;
import com.meridian.offer.service.OnboardingService;
import com.meridian.offer.web.dto.OnboardingDtos.*;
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
@RequestMapping("/api/offer/onboarding-tasks")
public class OnboardingController {

    private final OnboardingService onboardingService;
    private final CurrentOrgResolver currentOrgResolver;

    public OnboardingController(OnboardingService onboardingService, CurrentOrgResolver currentOrgResolver) {
        this.onboardingService = onboardingService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER')")
    public ResponseEntity<TaskResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateTaskRequest request) {
        var task = onboardingService.createTask(currentOrgResolver.resolve(jwt), request.offerId(), request.taskType(),
                request.ownerId(), request.approverId());
        return ResponseEntity.status(HttpStatus.CREATED).body(TaskResponse.from(task));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER')")
    public TaskResponse updateStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                      @Valid @RequestBody UpdateTaskStatusRequest request) {
        return TaskResponse.from(onboardingService.updateStatus(currentOrgResolver.resolve(jwt), id, request.status()));
    }

    @GetMapping
    public List<TaskResponse> list(@AuthenticationPrincipal Jwt jwt, @RequestParam(required = false) UUID offerId) {
        return onboardingService.listTasks(currentOrgResolver.resolve(jwt), offerId).stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/{id}")
    public TaskResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return TaskResponse.from(onboardingService.getTask(currentOrgResolver.resolve(jwt), id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER')")
    public TaskResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody UpdateTaskRequest request) {
        var task = onboardingService.updateTask(currentOrgResolver.resolve(jwt), id, request.taskType(), request.ownerId(), request.approverId());
        return TaskResponse.from(task);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER')")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        onboardingService.deleteTask(currentOrgResolver.resolve(jwt), id);
        return ResponseEntity.noContent().build();
    }
}
