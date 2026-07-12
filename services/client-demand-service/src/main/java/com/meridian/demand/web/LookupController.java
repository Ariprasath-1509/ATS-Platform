package com.meridian.demand.web;

import com.meridian.demand.security.CurrentOrgResolver;
import com.meridian.demand.service.LookupService;
import com.meridian.demand.web.dto.LookupDtos.*;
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
@RequestMapping("/api/demand")
public class LookupController {

    private final LookupService lookupService;
    private final CurrentOrgResolver currentOrgResolver;

    public LookupController(LookupService lookupService, CurrentOrgResolver currentOrgResolver) {
        this.lookupService = lookupService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping("/cost-centers")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER')")
    public ResponseEntity<CostCenterResponse> createCostCenter(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateCostCenterRequest request) {
        var cc = lookupService.createCostCenter(currentOrgResolver.resolve(jwt), request.name(), request.code());
        return ResponseEntity.status(HttpStatus.CREATED).body(CostCenterResponse.from(cc));
    }

    @GetMapping("/cost-centers")
    public List<CostCenterResponse> listCostCenters(@AuthenticationPrincipal Jwt jwt) {
        return lookupService.listCostCenters(currentOrgResolver.resolve(jwt)).stream().map(CostCenterResponse::from).toList();
    }

    @GetMapping("/cost-centers/{id}")
    public CostCenterResponse getCostCenter(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return CostCenterResponse.from(lookupService.getCostCenter(currentOrgResolver.resolve(jwt), id));
    }

    @PatchMapping("/cost-centers/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER')")
    public CostCenterResponse updateCostCenter(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody UpdateCostCenterRequest request) {
        return CostCenterResponse.from(lookupService.updateCostCenter(currentOrgResolver.resolve(jwt), id, request.name(), request.code()));
    }

    @DeleteMapping("/cost-centers/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER')")
    public ResponseEntity<Void> deleteCostCenter(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        lookupService.deleteCostCenter(currentOrgResolver.resolve(jwt), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/projects")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER','BD_MANAGER')")
    public ResponseEntity<ProjectResponse> createProject(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateProjectRequest request) {
        var p = lookupService.createProject(currentOrgResolver.resolve(jwt), request.clientId(), request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(ProjectResponse.from(p));
    }

    @GetMapping("/projects")
    public List<ProjectResponse> listProjects(@AuthenticationPrincipal Jwt jwt) {
        return lookupService.listProjects(currentOrgResolver.resolve(jwt)).stream().map(ProjectResponse::from).toList();
    }

    @GetMapping("/projects/{id}")
    public ProjectResponse getProject(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return ProjectResponse.from(lookupService.getProject(currentOrgResolver.resolve(jwt), id));
    }

    @PatchMapping("/projects/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER','BD_MANAGER')")
    public ProjectResponse updateProject(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody UpdateProjectRequest request) {
        return ProjectResponse.from(lookupService.updateProject(currentOrgResolver.resolve(jwt), id, request.name()));
    }

    @DeleteMapping("/projects/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER','BD_MANAGER')")
    public ResponseEntity<Void> deleteProject(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        lookupService.deleteProject(currentOrgResolver.resolve(jwt), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/role-taxonomies")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER')")
    public ResponseEntity<RoleTaxonomyResponse> createRoleTaxonomy(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateRoleTaxonomyRequest request) {
        var rt = lookupService.createRoleTaxonomy(currentOrgResolver.resolve(jwt), request.title());
        return ResponseEntity.status(HttpStatus.CREATED).body(RoleTaxonomyResponse.from(rt));
    }

    @GetMapping("/role-taxonomies")
    public List<RoleTaxonomyResponse> listRoleTaxonomies(@AuthenticationPrincipal Jwt jwt) {
        return lookupService.listRoleTaxonomies(currentOrgResolver.resolve(jwt)).stream().map(RoleTaxonomyResponse::from).toList();
    }

    @GetMapping("/role-taxonomies/{id}")
    public RoleTaxonomyResponse getRoleTaxonomy(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return RoleTaxonomyResponse.from(lookupService.getRoleTaxonomy(currentOrgResolver.resolve(jwt), id));
    }

    @PatchMapping("/role-taxonomies/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER')")
    public RoleTaxonomyResponse updateRoleTaxonomy(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody UpdateRoleTaxonomyRequest request) {
        return RoleTaxonomyResponse.from(lookupService.updateRoleTaxonomy(currentOrgResolver.resolve(jwt), id, request.title()));
    }

    @DeleteMapping("/role-taxonomies/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','RC_MANAGER')")
    public ResponseEntity<Void> deleteRoleTaxonomy(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        lookupService.deleteRoleTaxonomy(currentOrgResolver.resolve(jwt), id);
        return ResponseEntity.noContent().build();
    }
}
