package com.meridian.htd.web;

import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.BatchService;
import com.meridian.htd.web.dto.BatchDtos.*;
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
@RequestMapping("/api/htd/batches")
public class BatchController {

    private final BatchService batchService;
    private final CurrentOrgResolver currentOrgResolver;

    public BatchController(BatchService batchService, CurrentOrgResolver currentOrgResolver) {
        this.batchService = batchService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER')")
    public ResponseEntity<BatchResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateBatchRequest request) {
        var batch = batchService.createBatch(currentOrgResolver.resolve(jwt), request.batchCode(),
                request.rcManagerId(), request.mentorId(), request.startDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(BatchResponse.from(batch));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER')")
    public BatchResponse updateStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                       @Valid @RequestBody UpdateBatchStatusRequest request) {
        return BatchResponse.from(batchService.updateStatus(currentOrgResolver.resolve(jwt), id, request.status()));
    }

    @GetMapping
    public List<BatchResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return batchService.listBatches(currentOrgResolver.resolve(jwt)).stream().map(BatchResponse::from).toList();
    }

    @GetMapping("/{id}")
    public BatchResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return BatchResponse.from(batchService.getBatch(currentOrgResolver.resolve(jwt), id));
    }
}
