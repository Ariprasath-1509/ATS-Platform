package com.meridian.sourcing.web;

import com.meridian.sourcing.security.CurrentOrgResolver;
import com.meridian.sourcing.service.CandidateService;
import com.meridian.sourcing.web.dto.BulkCreateCandidatesRequest;
import com.meridian.sourcing.web.dto.BulkCreateCandidatesResponse;
import com.meridian.sourcing.web.dto.CandidateMatchResponse;
import com.meridian.sourcing.web.dto.CandidateResponse;
import com.meridian.sourcing.web.dto.CreateCandidateRequest;
import com.meridian.sourcing.web.dto.SearchByJdRequest;
import com.meridian.sourcing.web.dto.UpdateCandidateRequest;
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
@RequestMapping("/api/sourcing/candidates")
public class CandidateController {

    private final CandidateService candidateService;
    private final CurrentOrgResolver currentOrgResolver;

    public CandidateController(CandidateService candidateService, CurrentOrgResolver currentOrgResolver) {
        this.candidateService = candidateService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','HR_ADMIN')")
    public ResponseEntity<CandidateResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateCandidateRequest request) {
        var candidate = candidateService.createCandidate(currentOrgResolver.resolve(jwt), request.email(), request.firstName(),
                request.lastName(), request.phone(), request.resumeText(), request.location());
        return ResponseEntity.status(HttpStatus.CREATED).body(CandidateResponse.from(candidate));
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','HR_ADMIN')")
    public BulkCreateCandidatesResponse bulkCreate(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody BulkCreateCandidatesRequest request) {
        var result = candidateService.createCandidatesBulk(currentOrgResolver.resolve(jwt), request.candidates(), request.skipDuplicates());
        return new BulkCreateCandidatesResponse(result.succeeded().stream().map(CandidateResponse::from).toList(), result.failed());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','HR_ADMIN')")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        candidateService.deleteCandidate(currentOrgResolver.resolve(jwt), id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','HR_ADMIN')")
    public CandidateResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody UpdateCandidateRequest request) {
        var candidate = candidateService.updateCandidate(currentOrgResolver.resolve(jwt), id,
                request.firstName(), request.lastName(), request.phone(), request.resumeText(), request.location());
        return CandidateResponse.from(candidate);
    }

    @GetMapping
    public List<CandidateResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return candidateService.listCandidates(currentOrgResolver.resolve(jwt)).stream().map(CandidateResponse::from).toList();
    }

    @GetMapping("/bench")
    public List<CandidateResponse> bench(@AuthenticationPrincipal Jwt jwt) {
        return candidateService.bench(currentOrgResolver.resolve(jwt)).stream().map(CandidateResponse::from).toList();
    }

    @GetMapping("/{id}")
    public CandidateResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return CandidateResponse.from(candidateService.getCandidate(currentOrgResolver.resolve(jwt), id));
    }

    @PostMapping("/search-by-jd")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','HR_ADMIN')")
    public List<CandidateMatchResponse> searchByJd(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SearchByJdRequest request) {
        int limit = request.limit() != null ? request.limit() : 20;
        return candidateService.searchByJd(currentOrgResolver.resolve(jwt), request.jdText(), limit).stream()
                .map(CandidateMatchResponse::from).toList();
    }
}
