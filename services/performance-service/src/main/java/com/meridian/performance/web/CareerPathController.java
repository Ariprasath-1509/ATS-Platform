package com.meridian.performance.web;

import com.meridian.performance.security.CurrentOrgResolver;
import com.meridian.performance.service.CareerPathService;
import com.meridian.performance.web.dto.CareerPathDtos.CareerPathResponse;
import com.meridian.performance.web.dto.CareerPathDtos.CreateCareerPathRequest;
import com.meridian.performance.web.dto.CareerPathDtos.UpdateCareerPathRequest;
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
@RequestMapping("/api/performance/career-paths")
public class CareerPathController {

    private final CareerPathService careerPathService;
    private final CurrentOrgResolver currentOrgResolver;

    public CareerPathController(CareerPathService careerPathService, CurrentOrgResolver currentOrgResolver) {
        this.careerPathService = careerPathService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public ResponseEntity<CareerPathResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateCareerPathRequest request) {
        var careerPath = careerPathService.createCareerPath(currentOrgResolver.resolve(jwt), request.associateId(),
                request.targetRole(), request.skillGaps());
        return ResponseEntity.status(HttpStatus.CREATED).body(CareerPathResponse.from(careerPath));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public List<CareerPathResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return careerPathService.listCareerPaths(currentOrgResolver.resolve(jwt)).stream().map(CareerPathResponse::from).toList();
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN','CHRO')")
    public CareerPathResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody UpdateCareerPathRequest request) {
        var careerPath = careerPathService.updateCareerPath(currentOrgResolver.resolve(jwt), id, request.progress(), request.skillGaps());
        return CareerPathResponse.from(careerPath);
    }
}
