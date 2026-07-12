package com.meridian.demand.web;

import com.meridian.demand.security.CurrentClientResolver;
import com.meridian.demand.security.CurrentOrgResolver;
import com.meridian.demand.service.ClientService;
import com.meridian.demand.web.dto.ClientResponse;
import com.meridian.demand.web.dto.CreateClientRequest;
import com.meridian.demand.web.dto.UpdateClientRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/demand/clients")
public class ClientController {

    private final ClientService clientService;
    private final CurrentOrgResolver currentOrgResolver;
    private final CurrentClientResolver currentClientResolver;

    public ClientController(ClientService clientService, CurrentOrgResolver currentOrgResolver, CurrentClientResolver currentClientResolver) {
        this.clientService = clientService;
        this.currentOrgResolver = currentOrgResolver;
        this.currentClientResolver = currentClientResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','SALES_HEAD','BD_MANAGER')")
    public ResponseEntity<ClientResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateClientRequest request) {
        var client = clientService.createClient(currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null),
                request.name(), request.accountCode(), request.billingModel(), request.marginTargetPercent());
        return ResponseEntity.status(HttpStatus.CREATED).body(ClientResponse.from(client));
    }

    @GetMapping
    public List<ClientResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return clientService.listClients(currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null))
                .stream().map(ClientResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ClientResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return ClientResponse.from(clientService.getClient(currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null), id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','SALES_HEAD','BD_MANAGER')")
    public ClientResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody UpdateClientRequest request) {
        var client = clientService.updateClient(currentOrgResolver.resolve(jwt), currentClientResolver.resolve(jwt).orElse(null), id,
                request.name(), request.accountCode(), request.accountStatus(), request.approvalStatus(),
                request.billingModel(), request.marginTargetPercent());
        return ClientResponse.from(client);
    }
}
