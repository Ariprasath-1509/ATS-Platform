package com.meridian.deployment.web;

import com.meridian.deployment.security.CurrentOrgResolver;
import com.meridian.deployment.service.ProjectService;
import com.meridian.deployment.web.dto.ProjectDtos.CreateProjectRequest;
import com.meridian.deployment.web.dto.ProjectDtos.ProjectResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deployment/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final CurrentOrgResolver currentOrgResolver;

    public ProjectController(ProjectService projectService, CurrentOrgResolver currentOrgResolver) {
        this.projectService = projectService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN')")
    public ResponseEntity<ProjectResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateProjectRequest request) {
        var project = projectService.createProject(currentOrgResolver.resolve(jwt), request.code(), request.name(),
                request.clientId(), request.startDate(), request.endDate(), request.skillsNeeded());
        return ResponseEntity.status(HttpStatus.CREATED).body(ProjectResponse.from(project));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN')")
    public List<ProjectResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return projectService.listProjects(currentOrgResolver.resolve(jwt)).stream().map(ProjectResponse::from).toList();
    }
}
