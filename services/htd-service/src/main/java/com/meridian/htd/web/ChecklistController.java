package com.meridian.htd.web;

import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.OnboardingChecklistService;
import com.meridian.htd.web.dto.ChecklistDtos.*;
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
@RequestMapping("/api/htd/onboarding-checklist-items")
public class ChecklistController {

    private final OnboardingChecklistService onboardingChecklistService;
    private final CurrentOrgResolver currentOrgResolver;

    public ChecklistController(OnboardingChecklistService onboardingChecklistService, CurrentOrgResolver currentOrgResolver) {
        this.onboardingChecklistService = onboardingChecklistService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','MENTOR')")
    public ResponseEntity<ChecklistItemResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateChecklistItemRequest request) {
        var item = onboardingChecklistService.createItem(currentOrgResolver.resolve(jwt), request.batchResourceId(), request.itemName());
        return ResponseEntity.status(HttpStatus.CREATED).body(ChecklistItemResponse.from(item));
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','MENTOR')")
    public ChecklistItemResponse complete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return ChecklistItemResponse.from(onboardingChecklistService.markComplete(currentOrgResolver.resolve(jwt), id));
    }

    @GetMapping
    public List<ChecklistItemResponse> list(@AuthenticationPrincipal Jwt jwt, @RequestParam UUID batchResourceId) {
        return onboardingChecklistService.listByBatchResource(currentOrgResolver.resolve(jwt), batchResourceId).stream()
                .map(ChecklistItemResponse::from).toList();
    }
}
