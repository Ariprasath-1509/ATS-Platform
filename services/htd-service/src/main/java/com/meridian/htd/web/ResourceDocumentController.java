package com.meridian.htd.web;

import com.meridian.htd.security.CurrentOrgResolver;
import com.meridian.htd.service.ResourceDocumentService;
import com.meridian.htd.web.dto.ResourceDocumentDtos.*;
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
@RequestMapping("/api/htd/resource-documents")
public class ResourceDocumentController {

    private final ResourceDocumentService resourceDocumentService;
    private final CurrentOrgResolver currentOrgResolver;

    public ResourceDocumentController(ResourceDocumentService resourceDocumentService, CurrentOrgResolver currentOrgResolver) {
        this.resourceDocumentService = resourceDocumentService;
        this.currentOrgResolver = currentOrgResolver;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYS_ADMIN','RC_MANAGER','MENTOR')")
    public ResponseEntity<DocumentResponse> add(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddDocumentRequest request) {
        var document = resourceDocumentService.addDocument(currentOrgResolver.resolve(jwt), request.batchResourceId(),
                request.documentType(), request.fileReference(), request.uploadedById());
        return ResponseEntity.status(HttpStatus.CREATED).body(DocumentResponse.from(document));
    }

    @GetMapping
    public List<DocumentResponse> list(@AuthenticationPrincipal Jwt jwt, @RequestParam UUID batchResourceId) {
        return resourceDocumentService.listByBatchResource(currentOrgResolver.resolve(jwt), batchResourceId).stream()
                .map(DocumentResponse::from).toList();
    }
}
