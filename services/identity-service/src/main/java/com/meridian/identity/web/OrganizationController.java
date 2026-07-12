package com.meridian.identity.web;

import com.meridian.identity.service.OrganizationService;
import com.meridian.identity.web.dto.CreateOrganizationRequest;
import com.meridian.identity.web.dto.OrganizationResponse;
import com.meridian.identity.web.dto.UpdateOrganizationRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/identity/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @PostMapping
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public ResponseEntity<OrganizationResponse> createOrganization(@Valid @RequestBody CreateOrganizationRequest request) {
        var org = organizationService.createOrganization(request.name(), request.slug(), request.planTier());
        return ResponseEntity.status(HttpStatus.CREATED).body(OrganizationResponse.from(org));
    }

    @GetMapping
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public List<OrganizationResponse> listOrganizations() {
        return organizationService.listOrganizations().stream().map(OrganizationResponse::from).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public OrganizationResponse getOrganization(@PathVariable UUID id) {
        return OrganizationResponse.from(organizationService.getOrganization(id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public OrganizationResponse updateOrganization(@PathVariable UUID id, @RequestBody UpdateOrganizationRequest request) {
        var org = organizationService.updateOrganization(id, request.name(), request.planTier(), request.status());
        return OrganizationResponse.from(org);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SYS_ADMIN')")
    public ResponseEntity<Void> deleteOrganization(@PathVariable UUID id) {
        organizationService.deleteOrganization(id);
        return ResponseEntity.noContent().build();
    }
}
