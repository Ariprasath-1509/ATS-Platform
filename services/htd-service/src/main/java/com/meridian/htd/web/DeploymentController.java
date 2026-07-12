package com.meridian.htd.web;

import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.DeploymentService;
import com.meridian.htd.web.dto.DeploymentDtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/htd/deployment-records")
public class DeploymentController {

    private final DeploymentService deploymentService;
    private final CurrentOrgResolver currentOrgResolver;

    public DeploymentController(DeploymentService deploymentService, CurrentOrgResolver currentOrgResolver) {
        this.deploymentService = deploymentService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER')")
    public ResponseEntity<DeploymentRecordResponse> record(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RecordDeploymentRequest request) {
        var record = deploymentService.recordDeployment(currentOrgResolver.resolve(jwt), request.profileShareId(),
                request.clientId(), request.billingRate());
        return ResponseEntity.status(HttpStatus.CREATED).body(DeploymentRecordResponse.from(record));
    }

    @GetMapping
    public List<DeploymentRecordResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return deploymentService.listAll(currentOrgResolver.resolve(jwt)).stream().map(DeploymentRecordResponse::from).toList();
    }
}
