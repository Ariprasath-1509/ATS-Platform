package com.meridian.performance.web;

import com.meridian.performance.security.CurrentOrgResolver;
import com.meridian.performance.service.CertificationService;
import com.meridian.performance.web.dto.CertificationDtos.CertificationResponse;
import com.meridian.performance.web.dto.CertificationDtos.CreateCertificationRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/performance/certifications")
public class CertificationController {

    private final CertificationService certificationService;
    private final CurrentOrgResolver currentOrgResolver;

    public CertificationController(CertificationService certificationService, CurrentOrgResolver currentOrgResolver) {
        this.certificationService = certificationService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public ResponseEntity<CertificationResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateCertificationRequest request) {
        var certification = certificationService.createCertification(currentOrgResolver.resolve(jwt), request.associateId(),
                request.name(), request.issuer(), request.validUntil());
        return ResponseEntity.status(HttpStatus.CREATED).body(CertificationResponse.from(certification));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public List<CertificationResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return certificationService.listCertifications(currentOrgResolver.resolve(jwt)).stream().map(CertificationResponse::from).toList();
    }
}
