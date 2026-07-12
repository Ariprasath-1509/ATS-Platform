package com.meridian.demand.web;

import com.meridian.demand.security.CurrentClientResolver;
import com.meridian.demand.security.CurrentOrgResolver;
import com.meridian.demand.service.RequisitionService;
import com.meridian.demand.web.dto.CreateRequisitionRequest;
import com.meridian.demand.web.dto.RequisitionResponse;
import com.meridian.demand.web.dto.UpdateRequisitionRequest;
import com.meridian.demand.web.dto.UpdateRequisitionStatusRequest;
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
@RequestMapping("/api/demand/requisitions")
public class RequisitionController {

    private final RequisitionService requisitionService;
    private final CurrentOrgResolver currentOrgResolver;
    private final CurrentClientResolver currentClientResolver;

    public RequisitionController(RequisitionService requisitionService, CurrentOrgResolver currentOrgResolver,
                                  CurrentClientResolver currentClientResolver) {
        this.requisitionService = requisitionService;
        this.currentOrgResolver = currentOrgResolver;
        this.currentClientResolver = currentClientResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','HIRING_MANAGER')")
    public ResponseEntity<RequisitionResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateRequisitionRequest request) {
        var requisition = requisitionService.createFromDemand(currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null),
                request.clientDemandId(), request.costCenterId(), request.roleTaxonomyId(), request.hiringManagerId(),
                request.createdById(), request.jdText());
        return ResponseEntity.status(HttpStatus.CREATED).body(RequisitionResponse.from(requisition));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER')")
    public RequisitionResponse updateStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                             @Valid @RequestBody UpdateRequisitionStatusRequest request) {
        return RequisitionResponse.from(requisitionService.updateStatus(
                currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null), id, request.status()));
    }

    @GetMapping
    public List<RequisitionResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return requisitionService.listRequisitions(currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null))
                .stream().map(RequisitionResponse::from).toList();
    }

    @GetMapping("/{id}")
    public RequisitionResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return RequisitionResponse.from(requisitionService.getRequisition(
                currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null), id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','HIRING_MANAGER')")
    public RequisitionResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody UpdateRequisitionRequest request) {
        var requisition = requisitionService.updateRequisition(currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null),
                id, request.hiringManagerId(), request.jdText(), request.costCenterId(), request.roleTaxonomyId());
        return RequisitionResponse.from(requisition);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER')")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        requisitionService.deleteRequisition(currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null), id);
        return ResponseEntity.noContent().build();
    }
}
