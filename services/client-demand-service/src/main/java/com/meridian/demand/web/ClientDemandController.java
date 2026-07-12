package com.meridian.demand.web;

import com.meridian.demand.security.CurrentClientResolver;
import com.meridian.demand.security.CurrentOrgResolver;
import com.meridian.demand.service.ClientDemandService;
import com.meridian.demand.web.dto.AssignTeamRequest;
import com.meridian.demand.web.dto.ClientDemandResponse;
import com.meridian.demand.web.dto.RaiseDemandRequest;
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
@RequestMapping("/api/demand/demands")
public class ClientDemandController {

    private final ClientDemandService clientDemandService;
    private final CurrentOrgResolver currentOrgResolver;
    private final CurrentClientResolver currentClientResolver;

    public ClientDemandController(ClientDemandService clientDemandService, CurrentOrgResolver currentOrgResolver,
                                   CurrentClientResolver currentClientResolver) {
        this.clientDemandService = clientDemandService;
        this.currentOrgResolver = currentOrgResolver;
        this.currentClientResolver = currentClientResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','BD_MANAGER','BDE','CLIENT')")
    public ResponseEntity<ClientDemandResponse> raise(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RaiseDemandRequest request) {
        var scopedClientId = currentClientResolver.resolve(jwt);
        // A CLIENT-scoped caller can only ever raise demand as themselves --
        // the request body's clientId is ignored (not trusted) in that case,
        // so one client's user can't spoof another client's identity.
        UUID effectiveClientId = scopedClientId.orElseGet(request::clientId);
        if (effectiveClientId == null) {
            throw new IllegalArgumentException("clientId is required");
        }
        var demand = clientDemandService.raiseDemand(currentOrgResolver.resolve(jwt), scopedClientId.orElse(null),
                request.demandCode(), effectiveClientId, request.projectId(), request.raisedById());
        return ResponseEntity.status(HttpStatus.CREATED).body(ClientDemandResponse.from(demand));
    }

    @PatchMapping("/{id}/assign-team")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER')")
    public ClientDemandResponse assignTeam(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                            @Valid @RequestBody AssignTeamRequest request) {
        return ClientDemandResponse.from(clientDemandService.assignRecruitmentTeam(
                currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null), id, request.rcManagerId(), request.rcLeadId()));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','BD_MANAGER','RC_MANAGER')")
    public ClientDemandResponse cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return ClientDemandResponse.from(clientDemandService.cancel(
                currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null), id));
    }

    @GetMapping
    public List<ClientDemandResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return clientDemandService.listDemands(currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null))
                .stream().map(ClientDemandResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ClientDemandResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return ClientDemandResponse.from(clientDemandService.getDemand(
                currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null), id));
    }
}
