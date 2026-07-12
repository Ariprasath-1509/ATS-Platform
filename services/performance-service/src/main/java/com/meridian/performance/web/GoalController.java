package com.meridian.performance.web;

import com.meridian.performance.security.CurrentOrgResolver;
import com.meridian.performance.service.GoalService;
import com.meridian.performance.web.dto.GoalDtos.CreateGoalRequest;
import com.meridian.performance.web.dto.GoalDtos.GoalResponse;
import com.meridian.performance.web.dto.GoalDtos.UpdateGoalRequest;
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
@RequestMapping("/api/performance/goals")
public class GoalController {

    private final GoalService goalService;
    private final CurrentOrgResolver currentOrgResolver;

    public GoalController(GoalService goalService, CurrentOrgResolver currentOrgResolver) {
        this.goalService = goalService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public ResponseEntity<GoalResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateGoalRequest request) {
        var goal = goalService.createGoal(currentOrgResolver.resolve(jwt), request.associateId(), request.clientId(),
                request.ownerId(), request.title(), request.description(), request.quarter(), request.kpiType(), request.weight());
        return ResponseEntity.status(HttpStatus.CREATED).body(GoalResponse.from(goal));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public List<GoalResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return goalService.listGoals(currentOrgResolver.resolve(jwt)).stream().map(GoalResponse::from).toList();
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public GoalResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody UpdateGoalRequest request) {
        var goal = goalService.updateGoal(currentOrgResolver.resolve(jwt), id, request.progress(), request.status());
        return GoalResponse.from(goal);
    }
}
