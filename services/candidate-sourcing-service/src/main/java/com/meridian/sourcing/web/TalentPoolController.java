package com.meridian.sourcing.web;

import com.meridian.sourcing.security.CurrentOrgResolver;
import com.meridian.sourcing.service.TalentPoolService;
import com.meridian.sourcing.web.dto.PoolDtos.*;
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
@RequestMapping("/api/sourcing/pools")
public class TalentPoolController {

    private final TalentPoolService talentPoolService;
    private final CurrentOrgResolver currentOrgResolver;

    public TalentPoolController(TalentPoolService talentPoolService, CurrentOrgResolver currentOrgResolver) {
        this.talentPoolService = talentPoolService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','HR_ADMIN')")
    public ResponseEntity<TalentPoolResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreatePoolRequest request) {
        var pool = talentPoolService.createPool(currentOrgResolver.resolve(jwt), request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(TalentPoolResponse.from(pool));
    }

    @GetMapping
    public List<TalentPoolResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return talentPoolService.listPools(currentOrgResolver.resolve(jwt)).stream().map(TalentPoolResponse::from).toList();
    }

    @PostMapping("/{poolId}/members")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','HR_ADMIN')")
    public ResponseEntity<TalentPoolMemberResponse> addMember(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID poolId,
                                                               @Valid @RequestBody AddMemberRequest request) {
        var member = talentPoolService.addMember(currentOrgResolver.resolve(jwt), poolId, request.candidateId());
        return ResponseEntity.status(HttpStatus.CREATED).body(TalentPoolMemberResponse.from(member));
    }

    @GetMapping("/{poolId}/members")
    public List<TalentPoolMemberResponse> listMembers(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID poolId) {
        return talentPoolService.listMembers(currentOrgResolver.resolve(jwt), poolId).stream().map(TalentPoolMemberResponse::from).toList();
    }

    @DeleteMapping("/{poolId}/members/{candidateId}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','HR_ADMIN')")
    public ResponseEntity<Void> removeMember(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID poolId, @PathVariable UUID candidateId) {
        talentPoolService.removeMember(currentOrgResolver.resolve(jwt), poolId, candidateId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public TalentPoolResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return TalentPoolResponse.from(talentPoolService.getPool(currentOrgResolver.resolve(jwt), id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','HR_ADMIN')")
    public TalentPoolResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody UpdatePoolRequest request) {
        return TalentPoolResponse.from(talentPoolService.updatePool(currentOrgResolver.resolve(jwt), id, request.name()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RECRUITER','HR_ADMIN')")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        talentPoolService.deletePool(currentOrgResolver.resolve(jwt), id);
        return ResponseEntity.noContent().build();
    }
}
