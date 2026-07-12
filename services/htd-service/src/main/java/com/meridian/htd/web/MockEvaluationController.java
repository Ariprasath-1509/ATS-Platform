package com.meridian.htd.web;

import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.MockEvaluationService;
import com.meridian.htd.web.dto.MockEvaluationDtos.*;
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
@RequestMapping("/api/htd/mock-evaluations")
public class MockEvaluationController {

    private final MockEvaluationService mockEvaluationService;
    private final CurrentOrgResolver currentOrgResolver;

    public MockEvaluationController(MockEvaluationService mockEvaluationService, CurrentOrgResolver currentOrgResolver) {
        this.mockEvaluationService = mockEvaluationService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','MENTOR')")
    public ResponseEntity<MockEvaluationResponse> record(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RecordMockEvaluationRequest request) {
        var evaluation = mockEvaluationService.recordEvaluation(currentOrgResolver.resolve(jwt), request.batchResourceId(),
                request.mockNumber(), request.evaluatorId(), request.score(), request.feedback());
        return ResponseEntity.status(HttpStatus.CREATED).body(MockEvaluationResponse.from(evaluation));
    }

    @GetMapping
    public List<MockEvaluationResponse> list(@AuthenticationPrincipal Jwt jwt, @RequestParam UUID batchResourceId) {
        return mockEvaluationService.listByBatchResource(currentOrgResolver.resolve(jwt), batchResourceId).stream()
                .map(MockEvaluationResponse::from).toList();
    }
}
