package com.meridian.deployment.web;

import com.meridian.deployment.security.CurrentOrgResolver;
import com.meridian.deployment.service.AllocationService;
import com.meridian.deployment.web.dto.AllocationDtos.AllocationResponse;
import com.meridian.deployment.web.dto.AllocationDtos.CreateAllocationRequest;
import com.meridian.deployment.web.dto.AllocationDtos.UpdateAllocationRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/deployment/allocations")
public class AllocationController {

    private final AllocationService allocationService;
    private final CurrentOrgResolver currentOrgResolver;

    public AllocationController(AllocationService allocationService, CurrentOrgResolver currentOrgResolver) {
        this.allocationService = allocationService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN')")
    public ResponseEntity<AllocationResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateAllocationRequest request) {
        var allocation = allocationService.createAllocation(currentOrgResolver.resolve(jwt), request.associateId(), request.projectId(),
                request.allocationPercent() != null ? request.allocationPercent() : new BigDecimal("100"),
                request.billable() == null || request.billable(), request.billingRate(), request.costRate(),
                request.utilizationTarget(), request.approvedById(), request.notes());
        return ResponseEntity.status(HttpStatus.CREATED).body(AllocationResponse.from(allocation));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN')")
    public List<AllocationResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return allocationService.listAllocations(currentOrgResolver.resolve(jwt)).stream().map(AllocationResponse::from).toList();
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','HR_ADMIN')")
    public AllocationResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody UpdateAllocationRequest request) {
        var allocation = allocationService.updateAllocation(currentOrgResolver.resolve(jwt), id, request.allocationPercent(),
                request.endDate(), request.billable(), request.notes());
        return AllocationResponse.from(allocation);
    }
}
