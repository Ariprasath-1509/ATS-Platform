package com.meridian.htd.web;

import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.InterviewEvaluationService;
import com.meridian.htd.web.dto.InterviewEvaluationDtos.*;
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
@RequestMapping("/api/htd/interview-evaluations")
public class InterviewEvaluationController {

    private final InterviewEvaluationService interviewEvaluationService;
    private final CurrentOrgResolver currentOrgResolver;

    public InterviewEvaluationController(InterviewEvaluationService interviewEvaluationService, CurrentOrgResolver currentOrgResolver) {
        this.interviewEvaluationService = interviewEvaluationService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','MENTOR')")
    public ResponseEntity<EvaluationResponse> record(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RecordEvaluationRequest request) {
        var evaluation = interviewEvaluationService.recordEvaluation(currentOrgResolver.resolve(jwt), request.batchResourceId(),
                request.round(), request.evaluatorId(), request.score(), request.feedback(), request.recommendation());
        return ResponseEntity.status(HttpStatus.CREATED).body(EvaluationResponse.from(evaluation));
    }

    @GetMapping
    public List<EvaluationResponse> list(@AuthenticationPrincipal Jwt jwt, @RequestParam UUID batchResourceId) {
        return interviewEvaluationService.listByBatchResource(currentOrgResolver.resolve(jwt), batchResourceId).stream()
                .map(EvaluationResponse::from).toList();
    }
}
